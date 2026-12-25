/** 工具 id → 图标名映射；新增工具时在这里加一行即可 */
const MAP: Record<string, string> = {
  pdfCrop: 'crop',
  pdfSplit: 'split',
  pdfMerge: 'merge',
  pdfPrint: 'print',
  httpServer: 'http',
}

export function toolIcon(id: string): string {
  return MAP[id] || 'tools'
}
