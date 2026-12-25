/**
 * 命令行入口：从工具注册表动态生成子命令，与 GUI 共用同一份工具实现。
 * 用法：
 *   npm run cli -- --help
 *   npm run cli -- pdfCrop --file a.pdf --regions '[...]' --pages 1
 *   npm run cli -- pdfSplit --file a.pdf --mode each
 *   npm run cli -- pdfMerge --files a.pdf,b.pdf --output out.pdf
 */
import { Command } from 'commander'
import path from 'node:path'
import { fileURLToPath } from 'node:url'
import { readFileSync } from 'node:fs'
import { tools, manifests } from '../tools/registry'
import { setHttpHost } from '../tools/core/host'
import { loadConfig, saveConfig } from '../tools/http/config'
import { LocalHttpServer } from '../tools/http/server'
import type { Tool, ParamDef, ToolContext, ToolResult } from '../tools/core/types'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
// 产物在 dist/dist-cli/，package.json 在项目根（打包后为 asar 根），故上两级
const rootDir = path.join(__dirname, '../..')
const pkg = JSON.parse(readFileSync(path.join(rootDir, 'package.json'), 'utf8'))

// CLI 下注入 HTTP 服务宿主（配置文件在项目根 / exe 同目录的 config.json）
const configPath = path.join(rootDir, 'config.json')
let httpServer: LocalHttpServer | null = null
async function ensureHttpServer(): Promise<LocalHttpServer> {
  if (!httpServer) {
    const cfg = await loadConfig(configPath)
    httpServer = new LocalHttpServer(cfg, { manifests, getTool: (id) => tools.find((t) => t.id === id) })
  }
  return httpServer
}
setHttpHost({
  configPath,
  getStatus: async () => (await ensureHttpServer()).status,
  start: async (cfg) => {
    const srv = await ensureHttpServer()
    const final = cfg ? await saveConfig(configPath, cfg) : await loadConfig(configPath)
    return srv.start(final)
  },
  stop: async () => (await ensureHttpServer()).stop(),
  update: async (cfg) => {
    const srv = await ensureHttpServer()
    const final = await saveConfig(configPath, cfg)
    return srv.update(final)
  },
})

function defaultFor(p: ParamDef): any {
  if (p.default !== undefined) return p.default
  if (p.type === 'boolean') return false
  return undefined
}

function makeCliContext(toolId: string, verbose: boolean): ToolContext {
  return {
    progress(percent, message) {
      if (!verbose) return
      const bar = '█'.repeat(Math.round(percent / 5)).padEnd(20, '░')
      process.stdout.write(`\r[${bar}] ${percent}% ${message || ''}   `)
      if (percent >= 100) process.stdout.write('\n')
    },
    log(message) {
      if (verbose) console.log(`  · ${message}`)
    },
  }
}

function buildToolCommand(tool: Tool, program: Command): void {
  const cmd = program
    .command(tool.id)
    .description(tool.description + (tool.guiOnly ? '（此工具主要依赖图形界面）' : ''))

  for (const p of tool.params) {
    const flag = p.type === 'boolean'
      ? `--${p.key}`
      : `--${p.key} <${p.key}>`
    const desc = (p.description || p.label) + (p.required ? ' [必填]' : '')
    if (p.default !== undefined) cmd.option(flag, desc, defaultFor(p))
    else cmd.option(flag, desc)
  }

  cmd.option('-v, --verbose', '显示进度详情')
  cmd.action(async (opts) => {
    const params: Record<string, unknown> = {}
    for (const p of tool.params) {
      const value = opts[p.key]
      if (value !== undefined) params[p.key] = value
    }
    try {
      const result: ToolResult = await tool.run(params, makeCliContext(tool.id, !!opts.verbose))
      console.log(`\n✓ ${result.message}`)
      if (result.outputs && result.outputs.length) {
        console.log('产出文件：')
        result.outputs.forEach((f) => console.log(`  - ${f}`))
      }
    } catch (err: any) {
      console.error(`\n✗ 执行失败：${err?.message || String(err)}`)
      process.exitCode = 1
    }
  })
}

const program = new Command()
program
  .name('electron-toolkit')
  .description('Electron 工具箱 · 命令行入口')
  .version(pkg.version || '1.0.0')

for (const tool of tools) buildToolCommand(tool, program)

program.parseAsync(process.argv).catch((err) => {
  console.error(`✗ ${err?.message || String(err)}`)
  process.exitCode = 1
})
