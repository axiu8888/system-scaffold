import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath, URL } from 'node:url'


const prefix = 'web'//前缀
const apiHost = '127.0.0.1'//远程接口IP
// const apiHost = '192.168.1.92'//远程接口IP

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
    port: 4001,
    proxy: {
      '/api': {
        target: `http://${apiHost}:80`,
        changeOrigin: true,
      },
    },
  },
  preview: {
    port: 4001,
  },
})
