/**
 * PDF 按页切割：用 pdf-lib 复制页面到新文档，按「每页 / 分段 / 区间」三种方式输出多个 PDF。
 */
import { PDFDocument } from 'pdf-lib'
import { readFile, writeFile } from 'node:fs/promises'
import path from 'node:path'
import {
  type Tool, type ToolContext, type ToolResult,
  str, num, requireParam,
} from '../core/types'
import { ensureDir, defaultOutDir, uniquePath, baseName } from '../core/files'
import { pdfSplitManifest } from './manifest'

/** 把区间表达式解析成页码区间数组（1 开始、含端点），如 "1-3,5,7-9" */
function parseRanges(spec: string, total: number): Array<[number, number]> {
  const ranges: Array<[number, number]> = []
  for (const part of spec.split(',')) {
    const seg = part.trim()
    if (!seg) continue
    const m = seg.match(/^(\d+)\s*-\s*(\d+)$/)
    if (m) {
      const a = Math.max(1, Number(m[1]))
      const b = Math.min(total, Number(m[2]))
      if (a <= b) ranges.push([a, b])
    } else if (/^\d+$/.test(seg)) {
      const n = Number(seg)
      if (n >= 1 && n <= total) ranges.push([n, n])
    } else {
      throw new Error(`无法识别的区间：${seg}`)
    }
  }
  if (ranges.length === 0) throw new Error('区间列表没有匹配到任何页')
  return ranges
}

async function run(params: Record<string, unknown>, ctx: ToolContext): Promise<ToolResult> {
  const file = requireParam(params, 'file', 'PDF 文件')
  const mode = str(params, 'mode', 'each')
  const outDir = str(params, 'outDir') || defaultOutDir(file)

  const bytes = await readFile(file)
  const src = await PDFDocument.load(bytes)
  const total = src.getPageCount()
  await ensureDir(outDir)

  // 计算每个输出片段的页码区间
  const groups: Array<{ label: string; start: number; end: number }> = []
  if (mode === 'each') {
    for (let p = 1; p <= total; p++) groups.push({ label: `第${p}页`, start: p, end: p })
  } else if (mode === 'chunk') {
    const size = Math.max(1, num(params, 'chunkSize', 5))
    for (let start = 1; start <= total; start += size) {
      groups.push({ label: `${start}-${Math.min(total, start + size - 1)}`, start, end: Math.min(total, start + size - 1) })
    }
  } else if (mode === 'ranges') {
    for (const [start, end] of parseRanges(str(params, 'ranges', '1-3'), total)) {
      groups.push({ label: `${start}-${end}`, start, end })
    }
  } else {
    throw new Error(`未知的切割方式：${mode}`)
  }

  const outputs: string[] = []
  for (let i = 0; i < groups.length; i++) {
    const g = groups[i]
    const dest = await PDFDocument.create()
    const copied = await dest.copyPages(src, Array.from(
      { length: g.end - g.start + 1 }, (_, k) => g.start - 1 + k,
    ))
    copied.forEach((p) => dest.addPage(p))
    const saved = await dest.save()
    const outFile = await uniquePath(outDir, `${baseName(file)}_${g.label}`, 'pdf')
    await writeFile(outFile, saved)
    outputs.push(outFile)
    ctx.progress(Math.round(((i + 1) / groups.length) * 100), g.label)
  }

  return {
    message: `完成：拆分为 ${outputs.length} 个 PDF，输出到 ${outDir}`,
    outputs,
  }
}

export const pdfSplitTool: Tool = { ...pdfSplitManifest, run }
