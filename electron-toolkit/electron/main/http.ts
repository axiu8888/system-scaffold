/**
 * 主进程 HTTP 服务管理：确定可写配置文件位置、装配 LocalHttpServer、注入宿主能力。
 */
import path from 'node:path'
import { existsSync } from 'node:fs'
import { app } from 'electron'

import { loadConfig, saveConfig, type HttpConfig } from '../../tools/http/config'
import { LocalHttpServer, type HttpServerStatus } from '../../tools/http/server'
import { tools, manifests } from '../../tools/registry'
import type { HttpHost } from '../../tools/core/host'

let server: LocalHttpServer | null = null
let configPath = ''

/** 配置文件放在可写位置：开发=项目根，安装后=exe 同目录（asar 内只读） */
export function getConfigPath(): string {
  if (configPath) return configPath
  const root = process.env.APP_ROOT || ''
  // 开发环境项目根有 package.json，用项目根；安装后（asar 内只读）用 exe 同目录
  const exeDir = path.dirname(app.getPath('exe'))
  configPath = path.join(root && isDevRoot(root) ? root : exeDir, 'config.json')
  return configPath
}

function isDevRoot(dir: string): boolean {
  try {
    return existsSync(path.join(dir, 'package.json')) &&
      !dir.includes('win-unpacked') && !dir.includes('app.asar')
  } catch {
    return false
  }
}

/** 初始化 HTTP 服务宿主；返回自动启动状态 */
export async function initHttpService(): Promise<HttpServerStatus> {
  const cfg = await loadConfig(getConfigPath())
  server = new LocalHttpServer(cfg, {
    manifests,
    getTool: (id) => tools.find((t) => t.id === id),
  })
  if (cfg.enabled) {
    try {
      return await server.start()
    } catch (err: any) {
      // 自动启动失败不应阻断应用启动，记录错误供界面查看
      return { running: false, config: cfg, error: err?.message || String(err) }
    }
  }
  return server.status
}

/** 供工具与 IPC 使用的宿主实现 */
export function httpHost(): HttpHost {
  if (!server) throw new Error('HTTP 服务尚未初始化')
  return {
    configPath: getConfigPath(),
    getStatus: async () => server!.status,
    start: async (cfg?: HttpConfig) => {
      const final = cfg ? await saveConfig(getConfigPath(), cfg) : (await loadConfig(getConfigPath()))
      return server!.start(final)
    },
    stop: async () => server!.stop(),
    update: async (cfg: HttpConfig) => {
      const final = await saveConfig(getConfigPath(), cfg)
      return server!.update(final)
    },
  }
}

/** 应用退出时关闭服务 */
export async function closeHttpService(): Promise<void> {
  if (server) await server.stop()
}
