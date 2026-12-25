/**
 * 工具插件的公共类型定义。
 * 本文件不依赖任何 Node 专有模块，可同时被渲染进程与主进程/命令行引用。
 */

/** 参数类型：决定 GUI 表单控件与 CLI 选项的解析方式 */
export type ParamType =
  | 'string'
  | 'textarea'
  | 'tasks'
  | 'number'
  | 'boolean'
  | 'file'
  | 'dir'
  | 'select'
  | 'json'
  | 'pages'

export interface ParamOption {
  label: string
  value: string | number
}

/** 单个参数的定义（一份定义同时驱动 GUI 表单、CLI 选项与参数校验） */
export interface ParamDef {
  key: string
  label: string
  type: ParamType
  required?: boolean
  default?: string | number | boolean
  description?: string
  placeholder?: string
  options?: ParamOption[]
  /** 文件选择对话框的扩展名过滤，例如 '.pdf' */
  accept?: string
  min?: number
  max?: number
  step?: number
  /** GUI 分组标题；相同 group 的字段渲染在同一分组下 */
  group?: string
}

/** 工具元信息（渲染进程可见，用于工具箱首页与路由） */
export interface ToolMeta {
  /** 唯一标识，同时作为 CLI 子命令名与 GUI 路由 id */
  id: string
  name: string
  description: string
  category: string
  /** 仅界面可用（如打印需要 Electron 窗口），CLI 列表中会标注但不生成命令 */
  guiOnly?: boolean
  /** 指定自定义界面组件；不填则用通用动态表单 */
  view?: 'auto' | 'pdfCrop'
}

/** 工具清单 = 元信息 + 参数定义（纯数据，渲染进程可安全引用） */
export interface ToolManifest extends ToolMeta {
  params: ParamDef[]
}

/** 工具执行上下文：由入口层注入，屏蔽 GUI / CLI 差异 */
export interface ToolContext {
  /** 进度 0-100 */
  progress(percent: number, message?: string): void
  /** 输出一条日志 */
  log(message: string): void
  /** 取消信号（可选） */
  signal?: AbortSignal
}

/** 切图区域：坐标为 0-1 归一化值 */
export interface CropRegion {
  name: string
  x: number
  y: number
  w: number
  h: number
}

/** 工具执行结果 */
export interface ToolResult {
  message: string
  /** 产出文件路径列表 */
  outputs?: string[]
  /** 结构化数据（如 PDF 信息） */
  data?: unknown
}

/** 完整工具 = 清单 + 执行函数（仅 Node 侧引用） */
export interface Tool extends ToolManifest {
  run(params: Record<string, unknown>, ctx: ToolContext): Promise<ToolResult>
}

/** 把参数原始值转成字符串 */
export function str(params: Record<string, unknown>, key: string, fallback = ''): string {
  const v = params[key]
  return v === undefined || v === null || v === '' ? fallback : String(v)
}

/** 把参数原始值转成数字 */
export function num(params: Record<string, unknown>, key: string, fallback = 0): number {
  const v = params[key]
  if (v === undefined || v === null || v === '') return fallback
  const n = Number(v)
  return Number.isFinite(n) ? n : fallback
}

/** 把参数原始值转成布尔 */
export function bool(params: Record<string, unknown>, key: string, fallback = false): boolean {
  const v = params[key]
  if (v === undefined || v === null) return fallback
  return v === true || v === 'true' || v === '1' || v === 1
}

/** 必填校验，缺失时抛出可读错误 */
export function requireParam(params: Record<string, unknown>, key: string, label: string): string {
  const v = str(params, key)
  if (!v) throw new Error(`缺少必填参数「${label}」`)
  return v
}
