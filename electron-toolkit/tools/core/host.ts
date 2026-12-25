/**
 * 宿主能力注入点：tools 核心层不直接 import electron，
 * 由主进程启动时注入需要窗口的能力（如打印），CLI 环境未注入时给出友好提示。
 */
import type { PaperSize } from '../pdf-print/options'
import type { ExportTask } from '../pdf-print/sources'
import type { HttpConfig } from '../http/config'
import type { HttpServerStatus } from '../http/server'

/** 传给主进程的打印选项：字段与 manifest 参数一一对应，单位沿用 GUI 输入 */
export interface PrintOptions {
  paperSize: PaperSize
  customWidth: number
  customHeight: number
  orientation: 'portrait' | 'landscape'
  scaleFactor: number
  pages: string
  copies: number
  collate: boolean
  marginTop: number
  marginBottom: number
  marginLeft: number
  marginRight: number
  showHeaderFooter: boolean
  header: string
  footer: string
  deviceName: string
  color: boolean
  printBackground: boolean
  duplexMode: 'simplex' | 'shortEdge' | 'longEdge'
  silent: boolean
  /** 输出方式：保存到文件 / 打印机打印 / 两者都要 */
  outputMode: 'file' | 'print' | 'both'
  /** 页面就绪策略：networkidle=等网络空闲（默认）/ dom=只等DOM / none=不等 */
  waitStrategy: 'networkidle' | 'dom' | 'none'
  /** 网络空闲静默时长（毫秒）：连续这么久无在途请求才算就绪 */
  idleMs: number
  /** 就绪后额外等待（毫秒）：即"加载完成后延迟几秒再打印" */
  extraWaitMs: number
  /** 最长等待（毫秒）：超时强制继续，防止卡死 */
  maxWaitMs: number
}

/** 传给宿主的导出任务列表（已解析） */
export type { ExportTask } from '../pdf-print/sources'

/** 打印处理返回产出的文件路径列表（保存为文件时非空） */
export type PrintHandler = (tasks: ExportTask[], options: PrintOptions) => Promise<string[]>

let printHandler: PrintHandler | null = null

/** 主进程调用：注入真实的打印实现 */
export function setPrintHandler(handler: PrintHandler): void {
  printHandler = handler
}

/** 工具调用：触发打印 */
export async function printPdf(tasks: ExportTask[], options: PrintOptions): Promise<string[]> {
  if (!printHandler) {
    throw new Error('打印功能需要图形界面支持，请通过应用界面调用（命令行模式不支持打印）')
  }
  return printHandler(tasks, options)
}

/** 当前是否可用 */
export function canPrint(): boolean {
  return printHandler !== null
}

/** HTTP 服务宿主能力：configPath 由宿主决定（开发=项目根，安装后=exe 同目录） */
export interface HttpHost {
  configPath: string
  getStatus(): Promise<HttpServerStatus>
  start(config?: HttpConfig): Promise<HttpServerStatus>
  stop(): Promise<HttpServerStatus>
  update(config: HttpConfig): Promise<HttpServerStatus>
}

let httpHost: HttpHost | null = null

/** 主进程 / CLI 调用：注入 HTTP 服务实现 */
export function setHttpHost(host: HttpHost): void {
  httpHost = host
}

/** 工具调用：获取 HTTP 宿主 */
export function getHttpHost(): HttpHost {
  if (!httpHost) throw new Error('HTTP 服务宿主尚未初始化')
  return httpHost
}
