import type { ToolManifest } from '../core/types'

export const pdfCropManifest: ToolManifest = {
  id: 'pdfCrop',
  name: 'PDF 区域切图',
  description: '把 PDF 页面按指定区域切成图片，可框选多个区域批量导出 PNG / JPG',
  category: 'PDF 处理',
  view: 'pdfCrop',
  params: [
    { key: 'file', label: 'PDF 文件', type: 'file', required: true, accept: '.pdf', description: '要切分的 PDF 文件路径' },
    { key: 'pages', label: '页码范围', type: 'pages', default: '1', description: '如 1、1-3、1,4,7；填 all 表示全部页' },
    { key: 'regions', label: '区域定义', type: 'json', required: true, description: 'JSON 数组：[{name,x,y,w,h}]，坐标为 0-1 归一化值；界面上可直接框选生成' },
    { key: 'scale', label: '清晰度倍率', type: 'number', default: 2, min: 0.5, max: 6, step: 0.5, description: '越大越清晰，文件也越大' },
    { key: 'format', label: '图片格式', type: 'select', default: 'png', options: [{ label: 'PNG', value: 'png' }, { label: 'JPG', value: 'jpeg' }] },
    { key: 'quality', label: 'JPG 质量', type: 'number', default: 0.92, min: 0.1, max: 1, step: 0.05, description: '仅 JPG 格式有效' },
    { key: 'outDir', label: '输出目录', type: 'dir', description: '留空则输出到 PDF 同目录下的「_输出」文件夹' },
  ],
}
