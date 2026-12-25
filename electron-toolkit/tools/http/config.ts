/**
 * 本地 HTTP 服务配置（纯 Node，无 electron 依赖，GUI / CLI / 主进程共用）。
 *
 * 配置文件为应用可写目录下的 config.json（打包后 asar 只读，不能放包内）：
 *   - 开发：项目根/config.json
 *   - 安装后：exe 同目录/config.json
 * 文件不存在时自动创建默认配置。
 */
import { readFile, writeFile } from 'node:fs/promises'

export interface HttpConfig {
  /** 是否启用本地 HTTP 服务（应用启动时自动开启） */
  enabled: boolean
  /** 监听地址，默认监听所有网卡 */
  host: string
  /** 监听端口 */
  port: number
  /** 所有接口挂载的路径前缀，如 /api */
  pathPrefix: string
}

export const DEFAULT_HTTP_CONFIG: HttpConfig = {
  enabled: false,
  host: '0.0.0.0',
  port: 18080,
  pathPrefix: '/api',
}

/** 规范化路径前缀：确保以 / 开头、不以 / 结尾；空值视为根路径 */
export function normalizePrefix(prefix: string): string {
  let p = (prefix || '').trim()
  if (!p || p === '/') return ''
  if (!p.startsWith('/')) p = `/${p}`
  p = p.replace(/\/+$/, '')
  return p
}

/** 校验并补全配置 */
export function normalizeConfig(input: Partial<HttpConfig> | undefined | null): HttpConfig {
  const src = input || {}
  const port = Number(src.port)
  return {
    enabled: typeof src.enabled === 'boolean' ? src.enabled : DEFAULT_HTTP_CONFIG.enabled,
    host: typeof src.host === 'string' && src.host.trim() ? src.host.trim() : DEFAULT_HTTP_CONFIG.host,
    port: Number.isInteger(port) && port > 0 && port <= 65535 ? port : DEFAULT_HTTP_CONFIG.port,
    pathPrefix: typeof src.pathPrefix === 'string'
      ? normalizePrefix(src.pathPrefix)
      : normalizePrefix(DEFAULT_HTTP_CONFIG.pathPrefix),
  }
}

/** 读取配置；文件不存在或损坏时回退默认并写回一份 */
export async function loadConfig(file: string): Promise<HttpConfig> {
  try {
    const raw = await readFile(file, 'utf8')
    return normalizeConfig(JSON.parse(raw))
  } catch {
    const cfg = { ...DEFAULT_HTTP_CONFIG }
    await saveConfig(file, cfg)
    return cfg
  }
}

/** 写入配置（格式化缩进，便于手工编辑） */
export async function saveConfig(file: string, config: HttpConfig): Promise<HttpConfig> {
  const cfg = normalizeConfig(config)
  await writeFile(file, JSON.stringify(cfg, null, 2) + '\n', 'utf8')
  return cfg
}
