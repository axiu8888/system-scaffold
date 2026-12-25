/**
 * 本地 HTTP 服务（纯 Node，不依赖 electron，主进程与 CLI 共用）。
 *
 * 把工具注册表里的能力以 HTTP 接口暴露出去，所有路由挂在 config.pathPrefix 下：
 *   GET  <prefix>/health          健康检查
 *   GET  <prefix>/tools           工具清单
 *   POST <prefix>/tools/<id>      执行工具（body 为工具参数 JSON）
 *
 * 默认监听 0.0.0.0（所有网卡），可通过 host 配置收窄到指定地址。
 */
import http, { type IncomingMessage, type ServerResponse } from 'node:http'
import type { ToolContext, ToolManifest } from '../core/types'
import type { HttpConfig } from './config'
import { normalizePrefix } from './config'

export interface HttpServerDeps {
  manifests: ToolManifest[]
  getTool: (id: string) => { run: (params: Record<string, unknown>, ctx: ToolContext) => Promise<any> } | undefined
}

export interface HttpServerStatus {
  running: boolean
  config: HttpConfig
  error?: string
}

export class LocalHttpServer {
  private server: http.Server | null = null
  private config: HttpConfig
  private deps: HttpServerDeps

  constructor(config: HttpConfig, deps: HttpServerDeps) {
    this.config = config
    this.deps = deps
  }

  get status(): HttpServerStatus {
    return { running: !!this.server, config: this.config }
  }

  /** 启动（已在运行则先按新配置重启） */
  async start(override?: HttpConfig): Promise<HttpServerStatus> {
    if (override) this.config = override
    if (this.server) await this.stop()
    const cfg = this.config
    const prefix = normalizePrefix(cfg.pathPrefix)
    const srv = http.createServer((req, res) => this.handle(req, res, prefix))

    try {
      await new Promise<void>((resolve, reject) => {
        srv.once('error', reject)
        srv.listen(cfg.port, cfg.host, () => {
          srv.removeListener('error', reject)
          resolve()
        })
      })
    } catch (err: any) {
      throw new Error(`HTTP 服务启动失败（${cfg.host}:${cfg.port}）：${err?.message || String(err)}`)
    }

    // 运行期错误（如端口冲突后异常）不再崩主进程
    srv.on('error', () => {})
    this.server = srv
    return this.status
  }

  /** 停止 */
  async stop(): Promise<HttpServerStatus> {
    const srv = this.server
    this.server = null
    if (!srv) return this.status
    await new Promise<void>((resolve) => srv.close(() => resolve()))
    return this.status
  }

  /** 更新配置；若正在运行则立即按新配置重启 */
  async update(config: HttpConfig): Promise<HttpServerStatus> {
    const wasRunning = !!this.server
    this.config = config
    if (wasRunning) return this.start()
    return this.status
  }

  /** 允许浏览器直接 fetch 本地接口（含 OPTIONS 预检） */
  private corsHeaders(): Record<string, string> {
    return {
      'Access-Control-Allow-Origin': '*',
      'Access-Control-Allow-Methods': 'GET, POST, OPTIONS',
      'Access-Control-Allow-Headers': 'Content-Type',
    }
  }

  private handle(req: IncomingMessage, res: ServerResponse, prefix: string): void | Promise<void> {
    if (req.method === 'OPTIONS') {
      res.writeHead(204, this.corsHeaders())
      return res.end()
    }
    const url = new URL(req.url || '/', `http://${req.headers.host || 'localhost'}`)
    let path = url.pathname
    try { path = decodeURIComponent(path) } catch { /* 保留原值 */ }
    // 只响应前缀下的路径，其余 404（避免服务误暴露其它请求）
    if (prefix && !path.startsWith(prefix + '/') && path !== prefix) {
      return this.json(res, 404, { error: '路径不存在' })
    }
    const rel = (prefix ? path.slice(prefix.length) : path).replace(/^\/+/, '')

    if (req.method === 'GET' && rel === 'health') {
      return this.json(res, 200, { ok: true, port: this.config.port, prefix: this.config.pathPrefix })
    }
    if (req.method === 'GET' && rel === 'tools') {
      return this.json(res, 200, { tools: this.deps.manifests })
    }
    const m = rel.match(/^tools\/([^/]+)$/)
    if (req.method === 'POST' && m) {
      const toolId = decodeURIComponent(m[1])
      return this.invokeTool(toolId, req, res)
    }
    this.json(res, 404, { error: '接口不存在' })
  }

  private async invokeTool(toolId: string, req: IncomingMessage, res: ServerResponse): Promise<void> {
    const tool = this.deps.getTool(toolId)
    if (!tool) return this.json(res, 404, { error: `未找到工具：${toolId}` })

    let body: Record<string, unknown> = {}
    try {
      const text = await readBody(req)
      if (text.trim()) {
        const parsed = JSON.parse(text)
        if (parsed && typeof parsed === 'object' && !Array.isArray(parsed)) body = parsed
        else return this.json(res, 400, { error: '请求体必须是 JSON 对象' })
      }
    } catch {
      return this.json(res, 400, { error: '请求体不是合法 JSON' })
    }

    const ctx: ToolContext = {
      progress() {}, // HTTP 无进度通道，忽略
      log() {},
    }
    try {
      const result = await tool.run(body, ctx)
      this.json(res, 200, result)
    } catch (err: any) {
      this.json(res, 500, { error: err?.message || String(err) })
    }
  }

  private json(res: ServerResponse, status: number, data: unknown): void {
    const body = JSON.stringify(data)
    res.writeHead(status, {
      'Content-Type': 'application/json; charset=utf-8',
      'Content-Length': Buffer.byteLength(body),
      ...this.corsHeaders(),
    })
    res.end(body)
  }
}

function readBody(req: IncomingMessage): Promise<string> {
  return new Promise((resolve, reject) => {
    const chunks: Buffer[] = []
    req.on('data', (c: Buffer) => chunks.push(c))
    req.on('end', () => resolve(Buffer.concat(chunks).toString('utf8')))
    req.on('error', reject)
  })
}
