/**
 * 渲染进程调用主进程的包装层：复用 ipc-kit 的 toPlain 净化 Vue Proxy 参数。
 * 详见 ipc-kit/README.md 的「为什么要在渲染侧净化」。
 */
import { toPlain } from '../ipc-kit/types'
import type { InvokeResult } from './api'

/** 执行工具：统一走 preload 暴露的 invokeTool → 'tool:invoke' 通道 */
export function invokeApi(toolId: string, params: Record<string, unknown>): Promise<InvokeResult> {
  return window.api.invokeTool(toolId, toPlain(params))
}

export { toPlain }
