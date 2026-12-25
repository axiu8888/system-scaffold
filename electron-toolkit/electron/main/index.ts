import { app, BrowserWindow, shell } from 'electron'
import { createRequire } from 'node:module'
import { fileURLToPath } from 'node:url'
import path from 'node:path'
import os from 'node:os'

import { registerIpc } from './ipc'
import { setPrintHandler, setHttpHost } from '../../tools/core/host'
import { printPdfFile } from './print'
import { initHttpService, httpHost, closeHttpService } from './http'

const require = createRequire(import.meta.url)
const __dirname = path.dirname(fileURLToPath(import.meta.url))

// 构建产物结构（全部收进 dist/）：
// dist/
//   ├─ dist/index.html            前端资源
//   ├─ dist-electron/main/index.js
//   └─ dist-electron/preload/index.mjs
// __dirname = <root>/dist/dist-electron/main
const BUILD_ROOT = path.join(__dirname, '../..')        // <root>/dist
process.env.APP_ROOT = path.join(__dirname, '../../..') // <root> 项目根（dev 时 public 在此）

export const MAIN_DIST = path.join(BUILD_ROOT, 'dist-electron')
export const RENDERER_DIST = path.join(BUILD_ROOT, 'dist')
export const VITE_DEV_SERVER_URL = process.env.VITE_DEV_SERVER_URL

process.env.VITE_PUBLIC = VITE_DEV_SERVER_URL
  ? path.join(process.env.APP_ROOT, 'public')
  : RENDERER_DIST

if (process.platform === 'win32' && os.release().startsWith('6.1')) app.disableHardwareAcceleration()
if (process.platform === 'win32') app.setAppUserModelId(app.getName())

if (!app.requestSingleInstanceLock()) {
  app.quit()
  process.exit(0)
}

let win: BrowserWindow | null = null
const preload = path.join(__dirname, '../preload/index.mjs')
const indexHtml = path.join(RENDERER_DIST, 'index.html')

async function createWindow() {
  win = new BrowserWindow({
    title: 'Electron 工具箱',
    width: 1180,
    height: 760,
    minWidth: 900,
    minHeight: 600,
    icon: path.join(process.env.VITE_PUBLIC, 'icon.png'),
    webPreferences: {
      preload,
      // 安全：保持 contextIsolation，渲染进程通过 preload 暴露的 api 访问能力
    },
  })

  if (VITE_DEV_SERVER_URL) {
    win.loadURL(VITE_DEV_SERVER_URL)
    win.webContents.openDevTools()
  } else {
    win.loadFile(indexHtml)
  }

  win.webContents.setWindowOpenHandler(({ url }) => {
    if (url.startsWith('https:') || url.startsWith('http:')) shell.openExternal(url)
    return { action: 'deny' }
  })
}

// 注入宿主能力：让 tools 层的打印工具能调用主进程的打印实现
setPrintHandler((tasks, options) => printPdfFile(tasks, options))

app.whenReady().then(async () => {
  await initHttpService()
  setHttpHost(httpHost())
  registerIpc()
  createWindow()
})

app.on('window-all-closed', () => {
  win = null
  if (process.platform !== 'darwin') app.quit()
})

app.on('before-quit', () => {
  void closeHttpService()
})

app.on('second-instance', () => {
  if (win) {
    if (win.isMinimized()) win.restore()
    win.focus()
  }
})

app.on('activate', () => {
  const allWindows = BrowserWindow.getAllWindows()
  if (allWindows.length) {
    allWindows[0].focus()
  } else {
    createWindow()
  }
})
