/**
 * 渲染进程包装（零业务依赖）。
 *
 * 为什么必须在渲染侧净化：contextBridge 暴露的方法，参数在跨边界进入 preload 前
 * 就会被结构化克隆一次；Vue reactive/ref 的 Proxy 会在那一步抛
 * "An object could not be cloned."，所以净化不能只放在 preload 里。
 */
import type { InvokeMap, EventMap, InvokeFn, OnFn, BuiltinInvokeMap } from './types'
import { toPlain } from './types'

export interface RendererKit<Inv extends InvokeMap, Evt extends EventMap> {
  invoke: InvokeFn<Inv>
  on: OnFn<Evt>
  openFile: (options?: { title?: string; filters?: any[]; multi?: boolean }) => Promise<string | string[]>
  openDir: () => Promise<string>
  saveFile: (options?: { title?: string; defaultPath?: string; filters?: any[] }) => Promise<string>
  reveal: (file: string) => Promise<void>
}

/** 基于 preload 暴露的 window.api 创建渲染侧包装；类型声明由使用方自行提供 */
export function createRendererKit<
  Inv extends BuiltinInvokeMap,
  Evt extends EventMap,
>(api: any = (window as any).api): RendererKit<Inv, Evt> {
  if (!api) throw new Error('window.api 未就绪，请确认 preload 已 exposeIpcKit')
  const invoke: any = (channel: string, ...args: any[]) =>
    api.invoke(channel, ...args.map(toPlain))
  return {
    invoke,
    on: (channel: any, listener: any) => api.on(channel, listener),
    openFile: (options) => invoke('kit:openFile', options),
    openDir: () => invoke('kit:openDir'),
    saveFile: (options) => invoke('kit:saveFile', options),
    reveal: (file) => invoke('kit:reveal', file),
  }
}

export { toPlain }
