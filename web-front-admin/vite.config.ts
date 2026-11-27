import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath, URL } from 'node:url'

const prefix = 'webAdmin'//前缀

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
    },
  },
  base: `/${prefix}/`,
  build: {
    outDir: `dist/${prefix}`,
  },
  server: {
    port: 4000,
    // history 模式刷新深链时回退到 index.html（Vite 默认已支持，显式写明）
    proxy: {
      '/api': {
        // target: 'http://192.168.1.92:80',
        target: 'http://127.0.0.1:8080',
        changeOrigin: true,
      },
    },
  },
  preview: {
    port: 4000,
  },
})
