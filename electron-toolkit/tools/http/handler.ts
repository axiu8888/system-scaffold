/**
 * 本地 HTTP 服务工具：把界面/CLI 的操作统一转为宿主能力调用。
 */
import {
  type Tool, type ToolContext, type ToolResult,
  str, num, bool,
} from '../core/types'
import { getHttpHost } from '../core/host'
import { normalizeConfig, type HttpConfig } from './config'
import { httpServerManifest } from './manifest'

function readConfigParams(params: Record<string, unknown>): Partial<HttpConfig> {
  const cfg: Partial<HttpConfig> = {}
  if (params.enabled !== undefined) cfg.enabled = bool(params, 'enabled', false)
  if (params.host !== undefined) cfg.host = str(params, 'host', '0.0.0.0')
  if (params.port !== undefined) cfg.port = num(params, 'port', 18080)
  if (params.pathPrefix !== undefined) cfg.pathPrefix = str(params, 'pathPrefix', '/api')
  return cfg
}

async function run(params: Record<string, unknown>, ctx: ToolContext): Promise<ToolResult> {
  const host = getHttpHost()
  const action = str(params, 'action', 'status')
  const overrides = readConfigParams(params)

  switch (action) {
    case 'start': {
      const current = await host.getStatus()
      const cfg = normalizeConfig({ ...current.config, ...overrides })
      const st = await host.start(cfg)
      const msg = `HTTP 服务已启动：http://${cfg.host}:${cfg.port}${cfg.pathPrefix}/`
      ctx.log(msg)
      return { message: msg, data: st }
    }
    case 'stop': {
      const st = await host.stop()
      const msg = 'HTTP 服务已停止'
      ctx.log(msg)
      return { message: msg, data: st }
    }
    case 'restart': {
      const current = await host.getStatus()
      const cfg = normalizeConfig({ ...current.config, ...overrides })
      const st = await host.start(cfg)
      const msg = `HTTP 服务已重启：http://${cfg.host}:${cfg.port}${cfg.pathPrefix}/`
      ctx.log(msg)
      return { message: msg, data: st }
    }
    case 'saveConfig': {
      const current = await host.getStatus()
      const cfg = normalizeConfig({ ...current.config, ...overrides })
      const st = await host.update(cfg)
      const msg = `配置已保存：http://${cfg.host}:${cfg.port}${cfg.pathPrefix}/（${st.running ? '运行中' : '未启动'}）`
      ctx.log(msg)
      return { message: msg, data: st }
    }
    case 'status':
    default: {
      const st = await host.getStatus()
      const c = st.config
      const msg = st.running
        ? `HTTP 服务运行中：http://${c.host}:${c.port}${c.pathPrefix}/`
        : `HTTP 服务未启动（配置：${c.host}:${c.port}${c.pathPrefix}，启动时自动启用=${c.enabled}）`
      return { message: msg, data: st }
    }
  }
}

export const httpServerTool: Tool = { ...httpServerManifest, run }
