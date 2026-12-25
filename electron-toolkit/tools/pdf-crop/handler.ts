/**
 * PDF 区域切图：把每页按归一化坐标区域裁成图片。
 * GUI 的框选界面产出的区域坐标与 CLI 传入的 JSON 走同一套逻辑。
 */
import { createCanvas } from '@napi-rs/canvas'
import path from 'node:path'
import {
  type Tool, type ToolContext, type ToolResult, type CropRegion,
  str, num, requireParam,
} from '../core/types'
import { loadPdf, renderPage, parsePages, closePdf } from '../core/pdf'
import { ensureDir, defaultOutDir, uniquePath, safeName, baseName } from '../core/files'
import { pdfCropManifest } from './manifest'

function parseRegions(raw: unknown): CropRegion[] {
  let value = raw
  if (typeof value === 'string') {
    try {
      value = JSON.parse(value)
    } catch {
      throw new Error('区域定义不是合法的 JSON 数组')
    }
  }
  if (!Array.isArray(value) || value.length === 0) {
    throw new Error('区域定义必须是非空数组，例如 [{"name":"区域1","x":0,"y":0,"w":1,"h":1}]')
  }
  return value.map((r: any, i: number) => {
    const x = Number(r.x), y = Number(r.y), w = Number(r.w), h = Number(r.h)
    if ([x, y, w, h].some((n) => !Number.isFinite(n))) {
      throw new Error(`第 ${i + 1} 个区域的坐标必须是数字`)
    }
    if (x < 0 || y < 0 || w <= 0 || h <= 0 || x + w > 1.001 || y + h > 1.001) {
      throw new Error(`第 ${i + 1} 个区域超出页面范围（x+y、w+h 需在 0-1 之间）`)
    }
    return { name: safeName(str(r, 'name', `区域${i + 1}`)), x, y, w, h }
  })
}

async function run(params: Record<string, unknown>, ctx: ToolContext): Promise<ToolResult> {
  const file = requireParam(params, 'file', 'PDF 文件')
  const regions = parseRegions(params.regions)
  const scale = num(params, 'scale', 2)
  const format = str(params, 'format', 'png') === 'jpeg' ? 'jpeg' : 'png'
  const quality = num(params, 'quality', 0.92)
  const outDir = str(params, 'outDir') || defaultOutDir(file)

  const doc = await loadPdf(file)
  try {
    const pages = parsePages(str(params, 'pages', '1'), doc.numPages)
    await ensureDir(outDir)
    const outputs: string[] = []
    const total = pages.length * regions.length
    let done = 0

    for (const page of pages) {
      // 整页渲染一次，所有区域从同一张位图上裁剪，保证框选预览与导出一致
      const rendered = await renderPage(doc, { page, scale, format, quality })
      const source = createCanvas(rendered.width, rendered.height)
      const sourceCtx = source.getContext('2d')
      // 用 PNG buffer 重建画布，以便按区域裁剪（renderPage 已渲染好像素）
      const { imageFromBuffer } = await import('./image')
      const img = await imageFromBuffer(rendered.buffer)
      sourceCtx.drawImage(img, 0, 0)

      for (const region of regions) {
        const sx = Math.round(region.x * rendered.width)
        const sy = Math.round(region.y * rendered.height)
        const sw = Math.max(1, Math.round(region.w * rendered.width))
        const sh = Math.max(1, Math.round(region.h * rendered.height))

        const cropped = createCanvas(sw, sh)
        cropped.getContext('2d').drawImage(source, sx, sy, sw, sh, 0, 0, sw, sh)
        const outFile = await uniquePath(
          outDir,
          `${baseName(file)}_p${page}_${region.name}`,
          format === 'jpeg' ? 'jpg' : 'png',
        )
        const { writeFile } = await import('node:fs/promises')
        const buf = format === 'jpeg'
          ? cropped.toBuffer('image/jpeg', quality)
          : cropped.toBuffer('image/png')
        await writeFile(outFile, buf)
        outputs.push(outFile)

        done++
        ctx.progress(Math.round((done / total) * 100), `第 ${page} 页 · ${region.name}`)
      }
    }

    return {
      message: `完成：共导出 ${outputs.length} 张图片到 ${outDir}`,
      outputs,
    }
  } finally {
    await closePdf(doc)
  }
}

export const pdfCropTool: Tool = { ...pdfCropManifest, run }
