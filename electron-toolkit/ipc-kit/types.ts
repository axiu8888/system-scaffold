/**
 * 通用 Electron IPC 类型契约（纯类型，主进程 / preload / 渲染进程共用）。
 *
 * 目标项目通过泛型参数声明自己的通道表：
 *   type Inv = { 'foo:get': [string, Foo] }   // [请求参数, 返回值]
 *   type Evt = { 'foo:progress': { percent: number } }
 * 支持 interface（无需索引签名）。
 */

export type FileFilter = { name: string; extensions: string[] }

export interface OpenFileOptions {
  title?: string
  filters?: FileFilter[]
  /** 是否允许多选，默认 false；开启时返回路径数组 */
  multi?: boolean
}

export interface SaveFileOptions {
  title?: string
  defaultPath?: string
  filters?: FileFilter[]
}

/** 内置文件通道（registerFileHandlers 注册） */
export interface BuiltinInvokeMap {
  'kit:openFile': [OpenFileOptions | undefined, string | string[]]
  'kit:openDir': [undefined, string]
  'kit:saveFile': [SaveFileOptions | undefined, string]
  'kit:reveal': [string, void]
}

/** invoke 通道表约束：通道名 -> [参数, 返回值] */
export type InvokeMap = object
/** event 通道表约束：通道名 -> payload */
export type EventMap = object

/** 取某通道的参数类型 */
export type Params<M, K extends keyof M> = M[K] extends [infer P, any] ? P : never
/** 取某通道的返回值类型 */
export type Result<M, K extends keyof M> = M[K] extends [any, infer R] ? R : never

/** invoke 函数签名：无参数通道可不传参 */
export type InvokeFn<M> = <K extends keyof M>(
  channel: K,
  ...args: Params<M, K> extends undefined ? [] : [Params<M, K>]
) => Promise<Result<M, K>>

/** 事件订阅函数签名：返回取消订阅函数 */
export type OnFn<M> = <K extends keyof M>(
  channel: K,
  listener: (payload: M[K]) => void
) => () => void

/** 把 Vue reactive / ref 等 Proxy 值转成可被 IPC 结构化克隆的纯数据 */
export function toPlain<T>(value: T): T {
  if (value === undefined || value === null) return value
  return JSON.parse(JSON.stringify(value))
}
