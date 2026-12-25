import fs from 'node:fs'
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { electronSimple } from 'vite-plugin-electron/multi-env'
import { notBundle } from 'vite-plugin-electron/plugin'

// https://vitejs.dev/config/
export default defineConfig(({ command }) => {
  // 只清理构建产物子目录，不删 dist 根目录整体：避免误伤同在 dist 下、可能被系统占用的其它内容
  for (const d of ['dist/dist', 'dist/dist-electron', 'dist/dist-cli']) {
    fs.rmSync(d, { recursive: true, force: true })
  }

  const isServe = command === 'serve'
  const isBuild = command === 'build'
  const sourcemap = isServe || !!process.env.VSCODE_DEBUG

  // 这些依赖保持 external，运行时从 node_modules 加载（electron-builder 会打包 dependencies）
  const sharedExternal = ['electron', 'pdf-lib', '@napi-rs/canvas', /^pdfjs-dist(\/|$)/, /^node:/]

  return {
    // 前端资源输出到 dist/dist（子目录名沿用 dist，便于区分渲染进程产物）
    build: { outDir: 'dist/dist' },
    plugins: [
      vue(),
      electronSimple({
        main: {
          input: 'electron/main/index.ts',
          options: {
            build: {
              sourcemap,
              minify: isBuild,
              outDir: 'dist/dist-electron/main',
              // 正常打包：把 tools/ 等本地 TS 一起编译进产物；第三方依赖保持 external
              rollupOptions: { external: sharedExternal },
            },
          },
        },
        preload: {
          input: 'electron/preload/index.ts',
          plugins: [notBundle()],
          options: {
            build: {
              sourcemap: sourcemap ? 'inline' : undefined,
              minify: isBuild,
              outDir: 'dist/dist-electron/preload',
            },
          },
        },
      }),
    ],
    clearScreen: false,
  }
})
