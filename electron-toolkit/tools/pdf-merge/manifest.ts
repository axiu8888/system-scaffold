import type { ToolManifest } from '../core/types'

export const pdfMergeManifest: ToolManifest = {
  id: 'pdfMerge',
  name: 'PDF 合并',
  description: '把多个 PDF 按指定顺序合并成一个文件',
  category: 'PDF 处理',
  params: [
    { key: 'files', label: 'PDF 文件列表', type: 'string', required: true, description: '多个文件路径，用英文逗号分隔，按书写顺序合并' },
    { key: 'output', label: '输出文件路径', type: 'file', required: true, description: '合并后的 PDF 保存路径（含文件名）' },
  ],
}
