/**
 * PDF 渲染公共能力：基于 pdfjs-dist + @napi-rs/canvas，在 Node 环境（主进程/CLI）把 PDF 页渲染成图片。
 * GUI 的可视化框选也复用这里的渲染结果，保证「界面看到的」与「最终导出的」完全一致。
 */
import { readFile } from 'node:fs/promises'
import { getDocument, type PDFDocumentProxy } from 'pdfjs-dist/legacy/build/pdf.mjs'
import { createCanvas, type Canvas } from '@napi-rs/canvas'

export interface CanvasEntry {
  canvas: Canvas
  context: ReturnType<Canvas['getContext']>
}

/** pdfjs 在 Node 下需要一个 canvas 工厂，这里用 @napi-rs/canvas 提供 */
export function createCanvasFactory() {
  return {
    create(width: number, height: number): CanvasEntry {
      const canvas = createCanvas(Math.max(1, Math.floor(width)), Math.max(1, Math.floor(height)))
      return { canvas, context: canvas.getContext('2d') }
    },
    reset(entry: CanvasEntry, width: number, height: number) {
      entry.canvas.width = Math.max(1, Math.floor(width))
      entry.canvas.height = Math.max(1, Math.floor(height))
    },
    destroy(entry: CanvasEntry) {
      entry.canvas.width = 0
      entry.canvas.height = 0
    },
  }
}

export type CanvasFactory = ReturnType<typeof createCanvasFactory>

/** 关闭文档并释放资源（兼容 pdfjs 新旧版本：新版用 cleanup，旧版用 destroy） */
export async function closePdf(doc: PDFDocumentProxy): Promise<void> {
  const d = doc as any
  try {
    if (typeof d.cleanup === 'function') await d.cleanup()
    else if (typeof d.destroy === 'function') await d.destroy()
  } catch {
    // 释放失败不影响主流程
  }
}

/** 每个文档对应一个 canvasFactory 实例，必须全程复用，否则 pdfjs 内部对象会与工厂不匹配 */
const docFactories = new WeakMap<PDFDocumentProxy, CanvasFactory>()

/** 从文件路径加载 PDF 文档 */
export async function loadPdf(file: string): Promise<PDFDocumentProxy> {
  const data = new Uint8Array(await readFile(file))
  const canvasFactory = createCanvasFactory()
  const doc = await getDocument({
    data,
    useSystemFonts: true,
    isEvalSupported: false,
    disableFontFace: true,
    canvasFactory,
  }).promise
  docFactories.set(doc, canvasFactory)
  return doc
}

export interface RenderOptions {
  /** 页码，1 开始 */
  page: number
  /** 缩放倍率，决定清晰度，默认 2 */
  scale?: number
  /** 输出格式 */
  format?: 'png' | 'jpeg'
  /** jpeg 质量 0-1 */
  quality?: number
}

export interface RenderedPage {
  buffer: Buffer
  width: number
  height: number
}

/**
 * 渲染指定页为图片 Buffer，并返回像素尺寸。
 * 区域坐标换算依赖返回的 width/height，故一并返回。
 */
export async function renderPage(doc: PDFDocumentProxy, options: RenderOptions): Promise<RenderedPage> {
  const { page: pageNo, scale = 2, format = 'png', quality = 0.92 } = options
  const total = doc.numPages
  if (pageNo < 1 || pageNo > total) {
    throw new Error(`页码 ${pageNo} 超出范围（1 - ${total}）`)
  }
  const page = await doc.getPage(pageNo)
  const viewport = page.getViewport({ scale })
  const width = Math.max(1, Math.floor(viewport.width))
  const height = Math.max(1, Math.floor(viewport.height))
  const canvasFactory = docFactories.get(doc) || createCanvasFactory()
  const { canvas, context } = canvasFactory.create(width, height)
  await page.render({ canvasContext: context, viewport, canvasFactory }).promise
  const buffer = format === 'jpeg'
    ? canvas.toBuffer('image/jpeg', quality)
    : canvas.toBuffer('image/png')
  return { buffer, width, height }
}

/**
 * 解析页码表达式为页码数组（1 开始）。
 * 支持：all / 1,3,5 / 1-5 / 1-3,7,9-10 / 2-（到末页）。
 */
export function parsePages(spec: string, total: number): number[] {
  const text = (spec || '').trim().toLowerCase()
  if (!text || text === 'all' || text === '全部') {
    return Array.from({ length: total }, (_, i) => i + 1)
  }
  const result = new Set<number>()
  for (const part of text.split(',')) {
    const seg = part.trim()
    if (!seg) continue
    const range = seg.match(/^(\d+)?\s*-\s*(\d+)?$/)
    if (range) {
      const start = range[1] ? Number(range[1]) : 1
      const end = range[2] ? Number(range[2]) : total
      for (let i = Math.min(start, end); i <= Math.max(start, end); i++) {
        if (i >= 1 && i <= total) result.add(i)
      }
    } else if (/^\d+$/.test(seg)) {
      const n = Number(seg)
      if (n >= 1 && n <= total) result.add(n)
    } else {
      throw new Error(`无法识别的页码表达式：${seg}`)
    }
  }
  if (result.size === 0) throw new Error(`页码表达式没有匹配到任何页：${spec}`)
  return [...result].sort((a, b) => a - b)
}
