/**
 * 主进程 IPC 工具箱（零业务依赖）。
 *
 * 用法：
 *   const kit = createMainKit<MyInvoke, MyEvent>()
 *   kit.handle('foo:get', async (_, id) => fetchFoo(id))
 *   kit.emit(win.webContents, 'foo:progress', { percent: 50 })
 *   registerFileHandlers(kit) // 可选：内置文件对话框通道
 */
import { ipcMain, dialog, shell, BrowserWindow, type WebContents } from 'electron'
import type {
  BuiltinInvokeMap, InvokeMap, EventMap, Params, Result,
  OpenFileOptions, SaveFileOptions,
} from './types'
import { toPlain } from './types'

type Handler<M, K extends keyof M> = (
  event: Electron.IpcMainInvokeEvent,
  ...args: Params<M, K> extends undefined ? [] : [Params<M, K>]
) => Result<M, K> | Promise<Result<M, K>>

export interface MainKit<Inv extends InvokeMap, Evt extends EventMap> {
  handle<K extends keyof Inv>(channel: K, handler: Handler<Inv, K>): void
  removeHandler(channel: keyof Inv): void
  emit<K extends keyof Evt>(target: WebContents, channel: K, payload: Evt[K]): void
  broadcast<K extends keyof Evt>(channel: K, payload: Evt[K]): void
}

export function createMainKit<Inv extends InvokeMap = BuiltinInvokeMap, Evt extends EventMap = Record<string, never>>(): MainKit<Inv, Evt> {
  return {
    handle(channel, handler) {
      const ch = String(channel)
      ipcMain.removeHandler(ch) // 允许重复注册覆盖（如热重载）
      ipcMain.handle(ch, async (event, ...args: any[]) => {
        const result = await (handler as any)(event, ...args)
        return toPlain(result)
      })
    },
    removeHandler(channel) {
      ipcMain.removeHandler(String(channel))
    },
    emit(target, channel, payload) {
      if (!target.isDestroyed()) target.send(String(channel), toPlain(payload))
    },
    broadcast(channel, payload) {
      const plain = toPlain(payload)
      for (const win of BrowserWindow.getAllWindows()) {
        if (!win.isDestroyed()) win.webContents.send(String(channel), plain)
      }
    },
  }
}

/** 注册内置文件对话框通道（openFile / openDir / saveFile / reveal） */
export function registerFileHandlers<Inv extends BuiltinInvokeMap, Evt extends EventMap>(
  kit: MainKit<Inv, Evt>,
): void {
  const focused = () => BrowserWindow.getFocusedWindow()
  const handle = kit.handle as any

  handle('kit:openFile', async (_event: Electron.IpcMainInvokeEvent, options?: OpenFileOptions) => {
    const opts = options || {}
    const cfg = {
      title: opts.title || '选择文件',
      properties: (opts.multi ? ['openFile', 'multiSelections'] : ['openFile']) as any,
      filters: opts.filters || [{ name: '所有文件', extensions: ['*'] }],
    }
    const win = focused()
    const res = win ? await dialog.showOpenDialog(win, cfg) : await dialog.showOpenDialog(cfg)
    return res.canceled ? (opts.multi ? [] : '') : (opts.multi ? res.filePaths : res.filePaths[0])
  })

  handle('kit:openDir', async () => {
    const cfg = { title: '选择目录', properties: ['openDirectory'] as any }
    const win = focused()
    const res = win ? await dialog.showOpenDialog(win, cfg) : await dialog.showOpenDialog(cfg)
    return res.canceled ? '' : res.filePaths[0]
  })

  handle('kit:saveFile', async (_event: Electron.IpcMainInvokeEvent, options?: SaveFileOptions) => {
    const opts = options || {}
    const cfg = {
      title: opts.title || '保存文件',
      defaultPath: opts.defaultPath,
      filters: opts.filters || [{ name: '所有文件', extensions: ['*'] }],
    }
    const win = focused()
    const res = win ? await dialog.showSaveDialog(win, cfg) : await dialog.showSaveDialog(cfg)
    return res.canceled ? '' : res.filePath
  })

  handle('kit:reveal', async (_event: Electron.IpcMainInvokeEvent, file: string) => {
    await shell.openPath(file)
  })
}
