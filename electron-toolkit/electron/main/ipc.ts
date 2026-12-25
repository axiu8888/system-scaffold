/**
 * 统一 IPC 分发：基于 ipc-kit，业务通道按 ipc-channels.ts 的契约注册。
 */
import type { AppInvokeMap, AppEventMap } from '../../ipc-channels'
import { createMainKit, registerFileHandlers } from '../../ipc-kit/main'
import { manifests, getTool } from '../../tools/registry'
import type { ToolContext } from '../../tools/core/types'
import { loadPdf, renderPage, closePdf } from '../../tools/core/pdf'
import { httpHost } from './http'

export function registerIpc(): void {
  const kit = createMainKit<AppInvokeMap, AppEventMap>()
  registerFileHandlers(kit)

  kit.handle('tool:list', () => manifests)

  kit.handle('tool:invoke', async (event, { toolId, params }) => {
    const tool = getTool(toolId)
    if (!tool) throw new Error(`未找到工具：${toolId}`)
    const ctx: ToolContext = {
      progress(percent, message) {
        kit.emit(event.sender, 'tool:progress', { toolId, percent, message })
      },
      log(message) {
        kit.emit(event.sender, 'tool:log', { toolId, message })
      },
    }
    return tool.run(params || {}, ctx)
  })

  kit.handle('tool:preview', async (_event, { file, page, scale }) => {
    if (!file) throw new Error('请先选择 PDF 文件')
    const doc = await loadPdf(file)
    try {
      const rendered = await renderPage(doc, { page: page || 1, scale: scale || 1.2, format: 'png' })
      return {
        dataUrl: `data:image/png;base64,${rendered.buffer.toString('base64')}`,
        width: rendered.width,
        height: rendered.height,
      }
    } finally {
      await closePdf(doc)
    }
  })

  kit.handle('http:status', async () => {
    const host = httpHost()
    return { ...(await host.getStatus()), configPath: host.configPath }
  })
}
