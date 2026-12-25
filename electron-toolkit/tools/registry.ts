/**
 * 工具注册表：新增一个功能 = 在 tools/ 下建一个目录 + 在这里注册一行。
 * GUI 首页、CLI 命令列表都从这两份清单自动生成，不需要改主流程。
 */
import type { Tool, ToolManifest } from './core/types'

import { pdfCropManifest } from './pdf-crop/manifest'
import { pdfCropTool } from './pdf-crop/handler'

import { pdfSplitManifest } from './pdf-split/manifest'
import { pdfSplitTool } from './pdf-split/handler'

import { pdfMergeManifest } from './pdf-merge/manifest'
import { pdfMergeTool } from './pdf-merge/handler'

import { pdfPrintManifest } from './pdf-print/manifest'
import { pdfPrintTool } from './pdf-print/handler'

import { httpServerManifest } from './http/manifest'
import { httpServerTool } from './http/handler'

/** 渲染进程可见的工具清单（纯数据，不含 Node 依赖） */
export const manifests: ToolManifest[] = [
  pdfCropManifest,
  pdfSplitManifest,
  pdfMergeManifest,
  pdfPrintManifest,
  httpServerManifest,
]

/** Node 侧完整工具表（含执行函数） */
export const tools: Tool[] = [
  pdfCropTool,
  pdfSplitTool,
  pdfMergeTool,
  pdfPrintTool,
  httpServerTool,
]

export function getManifest(id: string): ToolManifest | undefined {
  return manifests.find((m) => m.id === id)
}

export function getTool(id: string): Tool | undefined {
  return tools.find((t) => t.id === id)
}
