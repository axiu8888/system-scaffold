/**
 * 打包脚本：先编译，再按平台调 electron-builder。
 *
 * 平台与架构都在 electron-builder.json 里配好（每个平台 x64/arm64，mac 另含 universal）。
 * 本机只能打当前平台；win+mac+linux 全平台全架构靠 CI（.github/workflows/build.yml）：
 * 三个 runner 各打各的，最后汇总到一个 release。
 *
 * 用法：node scripts/package.mjs [--platform win|mac|linux]   （默认当前平台）
 */
import { spawnSync } from 'node:child_process'

const IS_WIN = process.platform === 'win32'
const npmCmd = IS_WIN ? 'npm.cmd' : 'npm'
const FLAG = { win32: '-w', darwin: '-m', linux: '-l' }
const NAME = { win32: 'win', darwin: 'mac', linux: 'linux' }
const host = process.platform

function run(cmd, args) {
  console.log(`\n> ${cmd} ${args.join(' ')}`)
  const r = spawnSync(cmd, args, { stdio: 'inherit', shell: IS_WIN, windowsHide: true })
  if (r.error) throw r.error
  if (r.status !== 0) throw new Error(`命令失败（退出码 ${r.status}）：${args.join(' ')}`)
}

if (process.argv.includes('--help') || process.argv.includes('-h')) {
  console.log('\n用法: node scripts/package.mjs [--platform win|mac|linux]')
  console.log('默认打当前系统平台；不传架构 = 打配置里的全部架构（x64/arm64/universal）。')
  console.log('要一次产出 win+mac+linux 全平台包，推 v* 标签触发 CI。\n')
  process.exit(0)
}

// 国内 GitHub 常不通，让 electron-builder 从镜像下二进制；用户已自定义则尊重
process.env.ELECTRON_BUILDER_BINARIES_MIRROR ||= 'https://registry.npmmirror.com/-/binary/electron-builder-binaries/'
process.env.ELECTRON_MIRROR ||= 'https://npmmirror.com/mirrors/electron/'

const idx = process.argv.indexOf('--platform')
const platform = idx >= 0 ? process.argv[idx + 1] : NAME[host]
if (!['win', 'mac', 'linux'].includes(platform)) throw new Error(`未知平台：${platform}（可选 win/mac/linux）`)

// 本机只能打当前平台：mac 包要在 macOS 签名，原生模块也按平台预编译
if (platform !== NAME[host]) {
  console.log(`当前是 ${NAME[host]}，打不了 ${platform} 包。请推 v* 标签触发 CI，让三个平台的 runner 并行打全平台包。`)
  process.exit(0)
}

try {
  console.log('\n=== 1/2 编译 ===')
  run(npmCmd, ['run', 'build:compile'])
  console.log(`\n=== 2/2 打包 ${platform}（全架构）===`)
  run(npmCmd, ['run', 'electron-builder', '--', FLAG[host]])
  console.log('\n✅ 完成，产物在 dist/release/<version>/')
} catch (e) {
  console.error('\n❌ 打包失败：', e?.message || e)
  process.exit(1)
}
