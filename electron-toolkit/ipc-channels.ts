/**
 * 本项目的 IPC 通道契约：一份类型定义驱动主进程、preload、渲染进程三端。
 * 泛型约定见 ipc-kit/types.ts：Inv = { 通道名: [参数, 返回值] }，Evt = { 通道名: payload }
 */
import type { ToolManifest, ToolResult } from './tools/core/types'
import type { HttpConfig } from './tools/http/config'
import type { BuiltinInvokeMap } from './ipc-kit/types'

export interface PreviewResult {
  dataUrl: string
  width: number
  height: number
}

export interface HttpStatusResult {
  running: boolean
  configPath: string
  error?: string
  config: HttpConfig
}

export type AppInvokeMap = BuiltinInvokeMap & {
  'tool:list': [undefined, ToolManifest[]]
  'tool:invoke': [{ toolId: string; params: Record<string, unknown> }, ToolResult]
  'tool:preview': [{ file: string; page: number; scale: number }, PreviewResult]
  'http:status': [undefined, HttpStatusResult]
}

export type AppEventMap = {
  'tool:progress': { toolId: string; percent: number; message?: string }
  'tool:log': { toolId: string; message: string }
}
