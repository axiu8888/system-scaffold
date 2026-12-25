/**
 * 预加载脚本：只暴露收窄后的 window.api，渲染进程不直接接触 ipcRenderer。
 * 所有工具都通过这一套固定 API 调用，新增工具不需要改这里。
 */
import { exposeIpcKit } from '../../ipc-kit/preload'
import type { AppInvokeMap, AppEventMap } from '../../ipc-channels'

// 基础能力（invoke/on/文件通道/入参净化/订阅解绑）全部由 ipc-kit 提供；
// 业务方法在暴露前追加，统一走 base.invoke（已含入参净化）
exposeIpcKit<AppInvokeMap, AppEventMap>('api', (base) => ({
  listTools: () => base.invoke('tool:list'),
  invokeTool: (toolId: string, params: Record<string, unknown>) =>
    base.invoke('tool:invoke', { toolId, params }),
  preview: (file: string, page: number, scale: number) =>
    base.invoke('tool:preview', { file, page, scale }),
  httpStatus: () => base.invoke('http:status'),
  onProgress: (cb: (payload: AppEventMap['tool:progress']) => void) => base.on('tool:progress', cb),
  onLog: (cb: (payload: AppEventMap['tool:log']) => void) => base.on('tool:log', cb),
}))

// 保留：移除首屏 loading 遮罩（electron-vite-vue 模板机制）
function domReady(condition: DocumentReadyState[] = ['complete', 'interactive']) {
  return new Promise((resolve) => {
    if (condition.includes(document.readyState)) {
      resolve(true)
    } else {
      document.addEventListener('readystatechange', () => {
        if (condition.includes(document.readyState)) resolve(true)
      })
    }
  })
}

const safeDOM = {
  append(parent: HTMLElement, child: HTMLElement) {
    if (!Array.from(parent.children).find((e) => e === child)) parent.appendChild(child)
  },
  remove(parent: HTMLElement, child: HTMLElement) {
    const found = Array.from(parent.children).find((e) => e === child)
    if (found) parent.removeChild(found)
  },
}

function useLoading() {
  const className = 'loaders-css__square-spin'
  const styleContent = `
@keyframes square-spin {
  25% { transform: perspective(100px) rotateX(180deg) rotateY(0); }
  50% { transform: perspective(100px) rotateX(180deg) rotateY(180deg); }
  75% { transform: perspective(100px) rotateX(0) rotateY(180deg); }
  100% { transform: perspective(100px) rotateX(0) rotateY(0); }
}
.${className} > div { animation-fill-mode: both; width: 50px; height: 50px; background: #fff;
  animation: square-spin 3s 0s cubic-bezier(0.09, 0.57, 0.49, 0.9) infinite; }
.app-loading-wrap { position: fixed; top: 0; left: 0; width: 100vw; height: 100vh;
  display: flex; align-items: center; justify-content: center; background: #282c34; z-index: 9; }
`
  const oStyle = document.createElement('style')
  const oDiv = document.createElement('div')
  oStyle.id = 'app-loading-style'
  oStyle.innerHTML = styleContent
  oDiv.className = 'app-loading-wrap'
  oDiv.innerHTML = `<div class="${className}"><div></div></div>`
  return {
    appendLoading() { safeDOM.append(document.head, oStyle); safeDOM.append(document.body, oDiv) },
    removeLoading() { safeDOM.remove(document.head, oStyle); safeDOM.remove(document.body, oDiv) },
  }
}

const { appendLoading, removeLoading } = useLoading()
domReady().then(appendLoading)
window.onmessage = (ev) => { ev.data?.payload === 'removeLoading' && removeLoading() }
setTimeout(removeLoading, 4999)
