/**
 * 打印参数定义与换算（纯数据层，不依赖 electron，GUI / CLI / 主进程共用）。
 */

/** 纸张尺寸：值为 Electron pageSize 可直接识别的枚举；custom 时用自定义宽高 */
export const PAPER_SIZES = [
  { value: 'A3', label: 'A3 (297×420mm)' },
  { value: 'A4', label: 'A4 (210×297mm)' },
  { value: 'A5', label: 'A5 (148×210mm)' },
  { value: 'A6', label: 'A6 (105×148mm)' },
  { value: 'Letter', label: 'Letter (8.5×11in)' },
  { value: 'Legal', label: 'Legal (8.5×14in)' },
  { value: 'Tabloid', label: 'Tabloid (11×17in)' },
  { value: 'custom', label: '自定义尺寸' },
] as const

export type PaperSize = (typeof PAPER_SIZES)[number]['value']

/**
 * 将用户输入的页码表达式解析成 Electron 的 pageRanges（0-based，含端点）。
 * 支持：all / 留空 / 1 / 1-3 / 1,3,5 / 1-3,7,9-10 / 2-（到末页）
 * @param spec 页码表达式
 * @param totalPages 文档总页数
 */
export function parsePageRanges(spec: string, totalPages: number): { from: number; to: number }[] {
  const text = (spec || '').trim().toLowerCase()
  if (!text || text === 'all' || text === '全部') return []

  const pages = new Set<number>()
  for (const part of text.split(',')) {
    const seg = part.trim()
    if (!seg) continue
    const range = seg.match(/^(\d+)?\s*-\s*(\d+)?$/)
    if (range) {
      const start = range[1] ? Number(range[1]) : 1
      const end = range[2] ? Number(range[2]) : totalPages
      for (let i = Math.min(start, end); i <= Math.max(start, end); i++) {
        if (i >= 1 && i <= totalPages) pages.add(i)
      }
    } else if (/^\d+$/.test(seg)) {
      const n = Number(seg)
      if (n >= 1 && n <= totalPages) pages.add(n)
    } else {
      throw new Error(`无法识别的页码表达式：${seg}`)
    }
  }
  if (pages.size === 0) return []

  // 把连续页码合并成区间，减少 pageRanges 条目数
  const sorted = [...pages].sort((a, b) => a - b)
  const ranges: { from: number; to: number }[] = []
  let start = sorted[0]
  let prev = sorted[0]
  for (let i = 1; i <= sorted.length; i++) {
    const cur = sorted[i]
    if (cur !== prev + 1) {
      ranges.push({ from: start - 1, to: prev - 1 }) // 转 0-based
      start = cur
    }
    prev = cur
  }
  return ranges
}

/**
 * 毫米转 Chromium 打印边距单位（micron 微米）。
 * Electron 文档写 "pixels"，但底层 Chromium printing 实际按 micron 处理，1mm = 1000 micron。
 * 用于 webContents.print（物理打印）。
 */
export function mmToMicron(mm: number): number {
  return Math.round(mm * 1000)
}

/** 毫米转英寸，用于 webContents.printToPDF（纸张尺寸与边距单位为 inches） */
export function mmToInch(mm: number): number {
  return mm / 25.4
}

/** 标准纸张的毫米尺寸（宽 × 高，纵向）；custom 返回 null */
export function paperSizeMm(size: PaperSize): { width: number; height: number } | null {
  const table: Record<Exclude<PaperSize, 'custom'>, { width: number; height: number }> = {
    A3: { width: 297, height: 420 },
    A4: { width: 210, height: 297 },
    A5: { width: 148, height: 210 },
    A6: { width: 105, height: 148 },
    Letter: { width: 215.9, height: 279.4 },
    Legal: { width: 215.9, height: 355.6 },
    Tabloid: { width: 279.4, height: 431.8 },
  }
  return size === 'custom' ? null : table[size]
}

/**
 * 把用户填写的纯文本页眉/页脚包成 printToPDF 需要的 HTML 模板。
 * 支持占位符：{page} 当前页、{total} 总页数、{date} 日期、{title} 标题；内容居中显示。
 */
export function buildHeaderFooterTemplate(text: string): string {
  const escaped = text
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/\{page\}/gi, '<span class="pageNumber"></span>')
    .replace(/\{total\}/gi, '<span class="totalPages"></span>')
    .replace(/\{date\}/gi, '<span class="date"></span>')
    .replace(/\{title\}/gi, '<span class="title"></span>')
  return `<div style="font-size:10px;width:100%;padding:0 10mm;text-align:center;">${escaped}</div>`
}
