import type { ToolManifest } from '../core/types'

export const pdfSplitManifest: ToolManifest = {
  id: 'pdfSplit',
  name: 'PDF 按页切割',
  description: '把 PDF 按页码拆分成多个独立文件，支持固定页数或自定义页码区间',
  category: 'PDF 处理',
  params: [
    { key: 'file', label: 'PDF 文件', type: 'file', required: true, accept: '.pdf' },
    { key: 'mode', label: '切割方式', type: 'select', default: 'each', options: [
      { label: '每页一个文件', value: 'each' },
      { label: '按页数分段（如每 5 页一段）', value: 'chunk' },
      { label: '按区间切分（如 1-3,4-8）', value: 'ranges' },
    ] },
    { key: 'chunkSize', label: '每段页数', type: 'number', default: 5, min: 1, description: '仅「按页数分段」有效' },
    { key: 'ranges', label: '区间列表', type: 'string', default: '1-3', description: '仅「按区间切分」有效，逗号分隔，如 1-3,5,7-9' },
    { key: 'outDir', label: '输出目录', type: 'dir', description: '留空则输出到 PDF 同目录下的「_输出」文件夹' },
  ],
}
