/** window.api（preload 暴露）的 TypeScript 声明 */
import type { ToolManifest } from '../tools/core/types'

export interface PreviewResult {
  dataUrl: string
  width: number
  height: number
}

export interface InvokeResult {
  message: string
  outputs?: string[]
  data?: unknown
}

export interface Api {
  /** ipc-kit 通用 invoke：第一参数是通道名，不是工具 id */
  invoke(channel: string, data?: any): Promise<any>
  /** 执行工具：统一走 'tool:invoke' 通道 */
  invokeTool(toolId: string, params: Record<string, unknown>): Promise<InvokeResult>
  listTools(): Promise<ToolManifest[]>
  preview(file: string, page: number, scale: number): Promise<PreviewResult>
  openFile(options?: { title?: string; filters?: Array<{ name: string; extensions: string[] }> }): Promise<string>
  openDir(): Promise<string>
  saveFile(options?: { title?: string; defaultPath?: string; filters?: Array<{ name: string; extensions: string[] }> }): Promise<string>
  reveal(file: string): Promise<void>
  httpStatus(): Promise<{ running: boolean; configPath: string; error?: string; config: { enabled: boolean; host: string; port: number; pathPrefix: string } }>
  onProgress(callback: (payload: { toolId: string; percent: number; message?: string }) => void): () => void
  onLog(callback: (payload: { toolId: string; message: string }) => void): () => void
}

declare global {
  interface Window {
    api: Api
  }
}

export {}
