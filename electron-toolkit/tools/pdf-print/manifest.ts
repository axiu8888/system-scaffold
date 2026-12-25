import type { ToolManifest } from '../core/types'
import { PAPER_SIZES } from './options'

const G = {
  basic: '基本',
  wait: '加载等待',
  paper: '纸张与版式',
  margin: '页边距',
  header: '页眉 / 页脚',
  printer: '打印机与输出',
}

export const pdfPrintManifest: ToolManifest = {
  id: 'pdfPrint',
  name: 'PDF 打印 / 导出',
  description: '把 PDF、网页或本地 HTML 打印/导出为 PDF，支持批量，可配置纸张、方向、页数、页边距、页眉页脚等参数',
  category: 'PDF 处理',
  guiOnly: true,
  view: 'auto',
  params: [
    // 基本：一条任务 = 一行「来源 → 保存文件地址」映射
    { key: 'tasks', label: '导出任务', type: 'tasks', required: true, group: G.basic, description: '一行一个任务：左边填来源（本地 PDF/HTML 路径或 http(s) 网址），右边填该来源要保存成的文件地址。可增删行批量导出。' },
    { key: 'outputMode', label: '输出方式', type: 'select', default: 'file', options: [
      { label: '保存为 PDF 文件', value: 'file' },
      { label: '发送到打印机', value: 'print' },
      { label: '保存并打印', value: 'both' },
    ], group: G.basic, description: '保存为文件可应用纸张/边距/页眉页脚等排版参数；仅打印时保存地址可留空' },

    // 加载等待
    { key: 'waitStrategy', label: '就绪判定', type: 'select', default: 'networkidle', options: [
      { label: '网络空闲（推荐）', value: 'networkidle' },
      { label: '仅 DOM 加载完成', value: 'dom' },
      { label: '不等待，直接打印', value: 'none' },
    ], group: G.wait, description: '网页异步数据/图片较多时选「网络空闲」；本地文件选「仅 DOM」即可' },
    { key: 'extraWaitSec', label: '额外等待（秒）', type: 'number', default: 1, min: 0, max: 60, step: 0.5, group: G.wait, description: '页面就绪后再延迟几秒才打印，给渲染/动画留缓冲；0 表示不额外等待' },
    { key: 'idleSec', label: '空闲静默（秒）', type: 'number', default: 0.6, min: 0.1, max: 10, step: 0.1, group: G.wait, description: '「网络空闲」策略下，连续多少秒无新请求才算加载完成' },
    { key: 'maxWaitSec', label: '最长等待（秒）', type: 'number', default: 15, min: 1, max: 120, group: G.wait, description: '超时后强制继续，防止长轮询/动画页面一直等待' },

    // 纸张与版式
    { key: 'paperSize', label: '纸张大小', type: 'select', default: 'A4', options: PAPER_SIZES.map((p) => ({ label: p.label, value: p.value })), group: G.paper, description: 'A3 / A4 / A5 等标准纸张，或自定义' },
    { key: 'customWidth', label: '自定义纸宽', type: 'number', default: 210, min: 1, group: G.paper, description: '单位毫米；仅「纸张大小=自定义」时生效' },
    { key: 'customHeight', label: '自定义纸高', type: 'number', default: 297, min: 1, group: G.paper, description: '单位毫米；仅「纸张大小=自定义」时生效' },
    { key: 'orientation', label: '纸张方向', type: 'select', default: 'portrait', options: [
      { label: '纵向', value: 'portrait' },
      { label: '横向', value: 'landscape' },
    ], group: G.paper },
    { key: 'scaleFactor', label: '缩放比例', type: 'number', default: 100, min: 10, max: 500, group: G.paper, description: '百分比，100 表示原始大小' },

    // 页数范围
    { key: 'pages', label: '打印页数', type: 'string', default: '', group: G.basic, placeholder: '留空=全部，如 1-3,5,8-10', description: '要打印的页码范围，序号从 1 开始' },
    { key: 'copies', label: '打印份数', type: 'number', default: 1, min: 1, group: G.basic },
    { key: 'collate', label: '逐份打印', type: 'boolean', default: false, group: G.basic, description: '多份时按份整理而非按页' },

    // 页边距
    { key: 'marginTop', label: '上边距', type: 'number', default: 10, min: 0, group: G.margin, description: '单位毫米' },
    { key: 'marginBottom', label: '下边距', type: 'number', default: 10, min: 0, group: G.margin, description: '单位毫米' },
    { key: 'marginLeft', label: '左边距', type: 'number', default: 10, min: 0, group: G.margin, description: '单位毫米' },
    { key: 'marginRight', label: '右边距', type: 'number', default: 10, min: 0, group: G.margin, description: '单位毫米' },

    // 页眉 / 页脚
    { key: 'showHeaderFooter', label: '启用页眉页脚', type: 'boolean', default: false, group: G.header, description: '开启后页眉页脚内容才会打印' },
    { key: 'header', label: '页眉（表头）', type: 'string', default: '', group: G.header, placeholder: '如：XX公司 · 内部资料', description: '打印在每页顶部' },
    { key: 'footer', label: '页脚', type: 'string', default: '', group: G.header, placeholder: '如：第 1 页 / 共 10 页', description: '打印在每页底部' },

    // 打印机与输出
    { key: 'deviceName', label: '打印机名称', type: 'string', default: '', group: G.printer, placeholder: '留空=系统默认打印机', description: '系统定义的设备名，如 Brother_QL_820NWB' },
    { key: 'color', label: '彩色打印', type: 'boolean', default: true, group: G.printer },
    { key: 'printBackground', label: '打印背景图形', type: 'boolean', default: true, group: G.printer },
    { key: 'duplexMode', label: '双面打印', type: 'select', default: 'simplex', options: [
      { label: '单面', value: 'simplex' },
      { label: '短边翻转', value: 'shortEdge' },
      { label: '长边翻转', value: 'longEdge' },
    ], group: G.printer },
    { key: 'silent', label: '静默打印', type: 'boolean', default: false, group: G.printer, description: '开启后不弹打印对话框，直接用目标打印机' },
  ],
}
