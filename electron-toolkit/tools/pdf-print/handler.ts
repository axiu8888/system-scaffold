/**
 * PDF 打印：把参数组装为 PrintOptions，通过宿主注入的打印能力调用系统打印。
 * 实际打印在主进程用 BrowserWindow + webContents.print 实现（见 electron/main/print.ts）。
 */
import {
  type Tool, type ToolContext, type ToolResult,
  str, num, bool,
} from '../core/types'
import { printPdf, type PrintOptions } from '../core/host'
import { parseTasks } from './sources'
import { pdfPrintManifest } from './manifest'

async function run(params: Record<string, unknown>, ctx: ToolContext): Promise<ToolResult> {
  const tasks = parseTasks(params.tasks)
  if (tasks.length === 0) throw new Error('请至少添加一条任务（来源 + 保存文件地址）')
  const outputMode = str(params, 'outputMode', 'file') as PrintOptions['outputMode']
  // 保存为文件时，每条任务都必须有保存地址
  if (outputMode !== 'print') {
    const missing = tasks.filter((t) => !t.output)
    if (missing.length) throw new Error(`有 ${missing.length} 条任务未填写保存文件地址`)
  }
  ctx.log(`共 ${tasks.length} 条导出任务`)

  const options: PrintOptions = {
    paperSize: str(params, 'paperSize', 'A4') as PrintOptions['paperSize'],
    customWidth: num(params, 'customWidth', 210),
    customHeight: num(params, 'customHeight', 297),
    orientation: str(params, 'orientation', 'portrait') as PrintOptions['orientation'],
    scaleFactor: num(params, 'scaleFactor', 100),
    pages: str(params, 'pages', ''),
    copies: num(params, 'copies', 1),
    collate: bool(params, 'collate', false),
    marginTop: num(params, 'marginTop', 10),
    marginBottom: num(params, 'marginBottom', 10),
    marginLeft: num(params, 'marginLeft', 10),
    marginRight: num(params, 'marginRight', 10),
    showHeaderFooter: bool(params, 'showHeaderFooter', false),
    header: str(params, 'header', ''),
    footer: str(params, 'footer', ''),
    deviceName: str(params, 'deviceName', ''),
    color: bool(params, 'color', true),
    printBackground: bool(params, 'printBackground', true),
    duplexMode: str(params, 'duplexMode', 'simplex') as PrintOptions['duplexMode'],
    silent: bool(params, 'silent', false),
    outputMode,
    waitStrategy: str(params, 'waitStrategy', 'networkidle') as PrintOptions['waitStrategy'],
    idleMs: Math.round(num(params, 'idleSec', 0.6) * 1000),
    extraWaitMs: Math.round(num(params, 'extraWaitSec', 1) * 1000),
    maxWaitMs: Math.round(num(params, 'maxWaitSec', 15) * 1000),
  }

  const outputs = await printPdf(tasks, options)
  const count = tasks.length
  const modeText = options.outputMode === 'file'
    ? `已导出 ${outputs.length} 个 PDF 文件`
    : `已打印 ${count} 个来源`
  return {
    message: options.outputMode === 'both'
      ? `已导出 ${outputs.length} 个 PDF 文件并发送到打印机`
      : modeText,
    outputs,
  }
}

export const pdfPrintTool: Tool = { ...pdfPrintManifest, run }
