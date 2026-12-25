/**
 * PDF 打印 / 导出实现（主进程）：
 * 对来源列表逐个批量处理。来源可为本地 PDF、本地 HTML 或 http(s) 网页。
 * 按 outputMode 决定：用 printToPDF 保存为文件、用 webContents.print 物理打印，或两者都做。
 */
import { BrowserWindow } from 'electron'
import { pathToFileURL } from 'node:url'
import path from 'node:path'
import { mkdir, writeFile } from 'node:fs/promises'

import type { PrintOptions, ExportTask } from '../../tools/core/host'
import {
  mmToMicron, mmToInch, paperSizeMm, buildHeaderFooterTemplate,
} from '../../tools/pdf-print/options'
import { parseSourceLine, resolveOutputPath, type PrintSource } from '../../tools/pdf-print/sources'
import { waitUntilReady, type WaitOptions } from './page-ready'

/** 把来源地址转成可 loadURL 的 URL */
function sourceUrl(source: PrintSource): string {
  if (source.kind === 'url') return source.location
  return pathToFileURL(path.resolve(source.location)).href
}

/** 创建复用的隐藏窗口：整个批量过程只建一次，避免反复创建/销毁窗口导致 loadURL 竞态失败 */
function createWorkWindow(): BrowserWindow {
  return new BrowserWindow({
    show: false,
    width: 1280,
    height: 1600,
    webPreferences: {
      nodeIntegration: false,
      contextIsolation: true,
      plugins: true, // 允许内置 PDF 查看器渲染
    },
  })
}

/** 把来源载入已有窗口并等待就绪 */
async function loadIntoWindow(win: BrowserWindow, source: PrintSource, wait: WaitOptions): Promise<void> {
  // 统一用默认 session：独立 partition 无法加载 file:// PDF，也无法访问部分内网 URL（ERR_FAILED -2）。
  // 网络空闲判定改为页面内轮询（见 page-ready.ts），不再依赖 session/webRequest。
  try {
    await win.loadURL(sourceUrl(source))
    await waitUntilReady(win, wait)
  } catch (e: any) {
    throw new Error(`加载来源失败（${source.location}）：${e?.message || String(e)}`)
  }
}

/** 保存为 PDF 文件：用 printToPDF 应用纸张/边距/页眉页脚/页码等排版参数 */
async function saveAsPdf(win: BrowserWindow, outPath: string, options: PrintOptions): Promise<void> {
  await mkdir(path.dirname(outPath), { recursive: true })

  const stdSize = paperSizeMm(options.paperSize)
  const pageSize = stdSize
    ? options.paperSize // A3/A4/A5 等标准枚举
    : { width: mmToInch(options.customWidth), height: mmToInch(options.customHeight) }

  const buffer = await win.webContents.printToPDF({
    pageSize,
    landscape: options.orientation === 'landscape',
    scale: options.scaleFactor / 100,
    printBackground: options.printBackground,
    margins: {
      top: mmToInch(options.marginTop),
      bottom: mmToInch(options.marginBottom),
      left: mmToInch(options.marginLeft),
      right: mmToInch(options.marginRight),
    },
    // printToPDF 的 pageRanges 是 1-based 字符串，直接透传用户输入
    pageRanges: options.pages?.trim() || undefined,
    displayHeaderFooter: options.showHeaderFooter,
    headerTemplate: options.showHeaderFooter ? buildHeaderFooterTemplate(options.header) : undefined,
    footerTemplate: options.showHeaderFooter ? buildHeaderFooterTemplate(options.footer) : undefined,
    preferCSSPageSize: false,
  })
  await writeFile(outPath, buffer)
}

/** 物理打印：用 webContents.print */
async function printPhysical(win: BrowserWindow, options: PrintOptions): Promise<void> {
  const stdSize = paperSizeMm(options.paperSize)
  const pageSize = stdSize
    ? options.paperSize
    : { width: mmToMicron(options.customWidth), height: mmToMicron(options.customHeight) }

  await new Promise<void>((resolve, reject) => {
    win.webContents.print(
      {
        silent: options.silent,
        deviceName: options.deviceName || undefined,
        pageSize,
        landscape: options.orientation === 'landscape',
        scaleFactor: options.scaleFactor / 100,
        copies: options.copies,
        collate: options.collate,
        color: options.color,
        printBackground: options.printBackground,
        duplexMode: options.duplexMode,
        margins: {
          marginType: 'custom',
          top: mmToMicron(options.marginTop),
          bottom: mmToMicron(options.marginBottom),
          left: mmToMicron(options.marginLeft),
          right: mmToMicron(options.marginRight),
        },
      },
      (success, reason) => {
        if (success) resolve()
        else reject(new Error(`打印失败：${reason || '未知原因'}`))
      },
    )
  })
}

export async function printPdfFile(tasks: ExportTask[], options: PrintOptions): Promise<string[]> {
  const outputs: string[] = []
  const mode = options.outputMode || 'file'

  const wait: WaitOptions = {
    strategy: options.waitStrategy || 'networkidle',
    idleMs: options.idleMs,
    extraWaitMs: options.extraWaitMs,
    maxWaitMs: options.maxWaitMs,
  }

  // 整个批量只创建一个窗口，逐个 loadURL 切换来源；避免反复 new/destroy 窗口导致第二个来源 ERR_FAILED。
  const win = createWorkWindow()
  try {
    for (const task of tasks) {
      const source: PrintSource = parseSourceLine(task.source)
      await loadIntoWindow(win, source, wait)

      // 保存为文件：printToPDF，排版参数全部落地；保存到该任务自己的文件地址
      if (mode === 'file' || mode === 'both') {
        const outPath = path.resolve(resolveOutputPath(task, source))
        await saveAsPdf(win, outPath, options)
        outputs.push(outPath)
      }
      // 物理打印：both 模式打印刚生成的排版文件，print 模式打印来源本身
      if (mode === 'print' || mode === 'both') {
        if (mode === 'both' && outputs.length) {
          await loadIntoWindow(
            win,
            { kind: 'pdf', location: outputs[outputs.length - 1], name: 'print' },
            { ...wait, strategy: 'dom' }, // 本地 PDF 无需网络空闲判定
          )
          await printPhysical(win, options)
        } else {
          await printPhysical(win, options)
        }
      }
    }
  } finally {
    win.destroy()
  }

  return outputs
}
