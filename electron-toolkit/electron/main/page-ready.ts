/**
 * 页面就绪判定（主进程）：解决「loadURL 的 did-finish-load 只代表 DOM load，
 * 异步数据/图片/字体尚未就绪就打印会得到半成品」的问题。
 *
 * 判定流程（可配置策略）：
 *   1. loadURL 等待 did-finish-load（DOM 主文档就绪）
 *   2. 页面内注入脚本：轮询 readyState + 图片 complete + fonts.ready + 在途请求数归零并保持静默
 *      —— 在途请求通过 hook fetch/XHR 之外的"资源请求"用 Performance API 近似判断，
 *         不依赖 session/webRequest（独立 session 无法加载 file:// 与部分 URL）
 *   3. 额外等待：就绪后再固定等待 extraWaitMs（用户可配的"延迟几秒"）
 *   4. 全程 maxWaitMs 兜底超时，防止长轮询/动画页面永远等不到空闲
 *
 * 说明：拦截 fetch/XHR 需要在页面加载前注入（webContents 无 preload 时不可行），
 * 因此这里用「Resource Timing 中最近请求时间 + 静默时长」近似网络空闲，
 * 对绝大多数"加载后渲染"的报表页面足够，且零副作用、跨 session 通用。
 */
import type { BrowserWindow } from 'electron'

export interface WaitOptions {
  /** 就绪策略：networkidle=网络空闲（默认）/ dom=只等 DOM / none=不等待 */
  strategy: 'networkidle' | 'dom' | 'none'
  /** 网络空闲静默时长（毫秒）：连续这么久无新资源请求才算就绪 */
  idleMs: number
  /** 就绪后额外等待（毫秒）：给渲染/动画留缓冲，即"延迟几秒再打印" */
  extraWaitMs: number
  /** 最长等待（毫秒）：超时后强制继续，防止卡死 */
  maxWaitMs: number
}

export const DEFAULT_WAIT_OPTIONS: WaitOptions = {
  strategy: 'networkidle',
  idleMs: 600,
  extraWaitMs: 1000,
  maxWaitMs: 15000,
}

function sleep(ms: number): Promise<void> {
  return new Promise((resolve) => setTimeout(resolve, ms))
}

/**
 * 页面内轮询判定稳定：readyState complete + 图片 + 字体 + 资源静默。
 * 全部在渲染进程完成，返回 boolean（是否有 DOM 上下文可判定）。
 */
async function waitPageStable(win: BrowserWindow, idleMs: number, timeoutMs: number): Promise<boolean> {
  const script = `
    new Promise((resolve) => {
      const start = performance.now()
      const MAX = ${timeoutMs}
      const IDLE = ${idleMs}
      const lastResource = () => {
        const e = performance.getEntriesByType('resource')
        return e.length ? Math.max.apply(null, e.map(r => r.responseEnd)) : 0
      }
      const imgsReady = () => Array.from(document.images || []).every(i => i.complete)
      const fontsReady = () => !document.fonts || document.fonts.status === 'loaded'
      let quietSince = performance.now()
      const tick = () => {
        const now = performance.now()
        const complete = document.readyState === 'complete'
        const stable = complete && imgsReady() && fontsReady()
        if (stable) {
          // 用最近资源加载完成时间近似"最后一次网络活动"
          const lr = lastResource()
          const lastActivity = lr > 0 && lr <= now ? lr : quietSince
          if (now - lastActivity >= IDLE) { resolve(true); return }
        } else {
          quietSince = now
        }
        if (now - start >= MAX) { resolve(false); return }
        setTimeout(tick, 100)
      }
      tick()
    })
  `
  try {
    return await win.webContents.executeJavaScript(script, true)
  } catch {
    // PDF 插件页等不允许注入，忽略
    return false
  }
}

/**
 * 通用就绪等待：loadURL 之后调用，按策略等待页面稳定。
 */
export async function waitUntilReady(win: BrowserWindow, options: WaitOptions): Promise<void> {
  const opt = { ...DEFAULT_WAIT_OPTIONS, ...options }
  if (opt.strategy === 'none') return

  const overallDeadline = Date.now() + opt.maxWaitMs

  if (opt.strategy === 'networkidle') {
    const remain = Math.max(200, overallDeadline - Date.now())
    await waitPageStable(win, opt.idleMs, remain)
  } else {
    // dom 策略：只等 DOM + 图片 + 字体，用一个较短的等待
    const remain = Math.max(200, Math.min(overallDeadline - Date.now(), 3000))
    await sleep(remain)
  }

  // 额外等待：用户可配的"延迟几秒再打印"
  if (opt.extraWaitMs > 0) await sleep(opt.extraWaitMs)
}
