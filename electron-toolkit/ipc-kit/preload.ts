/**
 * preload 工具箱（零业务依赖）。
 *
 * 关键点：
 *   - contextBridge 只暴露收窄后的 API，不暴露整个 ipcRenderer
 *   - 所有入参在跨边界前 JSON 净化（剥离 Vue Proxy，避免 "An object could not be cloned"）
 *   - on() 返回取消订阅函数，内部保存 listener 引用，避免 removeListener 失效
 */
import { ipcRenderer, contextBridge } from 'electron'
import type { InvokeMap, EventMap, InvokeFn, OnFn, BuiltinInvokeMap } from './types'
import { toPlain } from './types'

export interface PreloadApi<Inv extends InvokeMap, Evt extends EventMap> {
  /** 通用 invoke 通道 */
  invoke: InvokeFn<Inv>
  /** 通用事件订阅，返回取消订阅函数 */
  on: OnFn<Evt>
  /** 内置文件 API（registerFileHandlers 配套） */
  openFile: (options?: { title?: string; filters?: any[]; multi?: boolean }) => Promise<string | string[]>
  openDir: () => Promise<string>
  saveFile: (options?: { title?: string; defaultPath?: string; filters?: any[] }) => Promise<string>
  reveal: (file: string) => Promise<void>
}

const listeners = new Map<string, Map<Function, (...args: any[]) => void>>()

export function createPreloadApi<Inv extends BuiltinInvokeMap, Evt extends EventMap>(): PreloadApi<Inv, Evt> {
  const invoke: any = (channel: string, ...args: any[]) =>
    ipcRenderer.invoke(channel, ...args.map(toPlain))

  const on: any = (channel: string, listener: (payload: any) => void) => {
    let bucket = listeners.get(channel)
    if (!bucket) { bucket = new Map(); listeners.set(channel, bucket) }
    const wrapped = (_event: unknown, payload: any) => listener(payload)
    bucket.set(listener, wrapped)
    ipcRenderer.on(channel, wrapped)
    return () => {
      const w = bucket?.get(listener)
      if (w) {
        ipcRenderer.removeListener(channel, w)
        bucket?.delete(listener)
      }
    }
  }

  return {
    invoke,
    on,
    openFile: (options) => invoke('kit:openFile', options),
    openDir: () => invoke('kit:openDir'),
    saveFile: (options) => invoke('kit:saveFile', options),
    reveal: (file) => invoke('kit:reveal', file),
  }
}

/** 暴露到 window[apiKey]（默认 window.api）；extend 可在暴露前追加业务方法 */
export function exposeIpcKit<Inv extends BuiltinInvokeMap, Evt extends EventMap>(
  apiKey = 'api',
  extend?: (base: PreloadApi<Inv, Evt>) => Record<string, any>,
): PreloadApi<Inv, Evt> & Record<string, any> {
  const base = createPreloadApi<Inv, Evt>()
  const api = extend ? { ...base, ...extend(base) } : base
  contextBridge.exposeInMainWorld(apiKey, api)
  return api
}
