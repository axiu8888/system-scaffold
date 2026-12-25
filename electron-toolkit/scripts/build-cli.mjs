/**
 * 构建 CLI 可执行脚本：用 Vite 自身的 build API 把 cli/index.ts + tools/ 打成一个 ESM 文件。
 * 第三方依赖（native 模块、pdfjs、electron）保持 external，运行时从 node_modules 加载。
 */
import { build } from 'vite'
import { readFileSync } from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const root = path.resolve(__dirname, '..')

// 把 dependencies 里的包全部 external（bare import 且不在相对路径）
const pkg = JSON.parse(readFileSync(path.join(root, 'package.json'), 'utf8'))
const external = [
  ...Object.keys(pkg.dependencies || {}),
  ...Object.keys(pkg.devDependencies || {}),
  /^node:/,
  'electron',
  'pdfjs-dist/legacy/build/pdf.mjs',
]

await build({
  configFile: false,
  root,
  logLevel: 'warn',
  build: {
    outDir: 'dist/dist-cli',
    emptyOutDir: true,
    target: 'node20',
    lib: {
      entry: path.join(root, 'cli/index.ts'),
      formats: ['es'],
      fileName: () => 'cli.mjs',
    },
    rollupOptions: {
      external,
      output: {
        banner: '#!/usr/bin/env node',
      },
    },
  },
})
