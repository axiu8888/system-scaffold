import axios, { type InternalAxiosRequestConfig } from 'axios'
import { useAuthStore } from '@/filedesk/stores/auth'
import { useUserStore } from '@/stores/user'
import router from '@/router'
import { API_PREFIX } from './prefix'
import { isAuthFailed, renewSession } from '@/utils/session'

/** 与主系统 R 一致的响应结构：success=true 且 code=200 为成功，数据在 result */
export interface R<T> {
  success: boolean
  code: number
  message: string
  result: T
  timestamp?: number
}

const http = axios.create({
  baseURL: API_PREFIX,
  timeout: 600000,
})

export async function getArrayBuffer(path: string) {
  const { data } = await http.get<ArrayBuffer>(path, { responseType: 'arraybuffer' })
  return data
}

export async function getBlob(path: string) {
  const { data } = await http.get<Blob>(path, { responseType: 'blob' })
  return data
}

/** Fetch blob and preserve response headers (e.g. Content-Disposition). */
export async function getBlobResponse(path: string) {
  return http.get<Blob>(path, { responseType: 'blob' })
}

http.interceptors.request.use((config) => {
  const auth = useAuthStore()
  if (auth.token) {
    // AxiosHeaders：用 set 保证 FormData 上传时 Authorization 一定带上
    if (typeof config.headers?.set === 'function') {
      config.headers.set('Authorization', `Bearer ${auth.token}`)
    } else {
      config.headers = config.headers || {}
      ;(config.headers as Record<string, string>).Authorization = `Bearer ${auth.token}`
    }
  }
  return config
})

http.interceptors.response.use(
  async (res) => {
    const rt = res.config.responseType
    if (rt === 'blob' || rt === 'arraybuffer') {
      return res
    }
    const data = res.data
    // R 约定：success=true 且 code=200 为成功；其余按业务失败处理
    if (data && typeof data === 'object' && 'success' in data && (!data.success || data.code !== 200)) {
      const config = res.config as RetryableConfig
      // accessToken 失效：先用 refreshToken 续期，成功就重放原请求
      if (canRenew(config) && !config.__renewed && (await renewSession())) {
        config.__renewed = true
        return http(config)
      }
      if (isAuthFailed(res.status, data)) {
        handleSessionExpired()
      }
      return Promise.reject(new Error(data.message || '请求失败'))
    }
    return res
  },
  async (err) => {
    const config = err.config as RetryableConfig | undefined
    const status = err.response?.status
    const body = err.response?.data
    if (isAuthFailed(status, body) && config && canRenew(config) && !config.__renewed) {
      if (await renewSession()) {
        config.__renewed = true
        return http(config)
      }
    }
    if (isAuthFailed(status, body)) {
      handleSessionExpired()
    }
    return Promise.reject(normalizeHttpError(err))
  },
)

/** 带续期标记的请求配置：同一个请求最多续期一次，避免无限重放 */
type RetryableConfig = InternalAxiosRequestConfig & { __renewed?: boolean }

/** 登录 / 刷新接口本身不参与续期 */
function canRenew(config?: { url?: string }): boolean {
  const url = config?.url || ''
  return !url.includes('/sys/login') && !url.includes('/sys/token/refresh')
}

/** 会话失效：清掉两边的登录态并跳登录页 */
export function handleSessionExpired() {
  const auth = useAuthStore()
  auth.logout()
  useUserStore().logout()
  router.push({ path: '/login' })
}

/** 把 axios 的 Network Error / 413 等转成可读中文 */
export function normalizeHttpError(err: unknown): Error {
  const e = err as {
    message?: string
    code?: string
    response?: { status?: number; data?: unknown }
    config?: { url?: string; method?: string }
  }
  const data = e.response?.data
  if (data && typeof data === 'object' && data !== null && 'message' in data) {
    const msg = String((data as { message?: unknown }).message || '').trim()
    if (msg) return new Error(msg)
  }
  const status = e.response?.status
  const url = e.config?.url || ''
  if (status === 401) {
    return new Error('未登录或登录已失效，请重新登录')
  }
  if (status === 403) {
    return new Error(
      url
        ? `没有权限或请求被拒绝（403）：${e.config?.method?.toUpperCase() || 'REQ'} ${url}`
        : '没有权限执行此操作（403）',
    )
  }
  if (status === 413) {
    return new Error('上传文件过大，已超过服务器或网关限制')
  }
  if (status === 502 || status === 504) {
    return new Error('网关超时或不可用，请稍后重试')
  }
  const msg = e.message || ''
  if (!e.response && (msg === 'Network Error' || e.code === 'ERR_NETWORK')) {
    if (url.includes('/upload') || url.includes('/files')) {
      return new Error('上传中断（网络断开或文件过大被拒绝）。若文件很大，请确认服务端已提高上传限制并已重启。')
    }
    return new Error('网络异常，请检查网络后重试')
  }
  if (err instanceof Error) return err
  return new Error(msg || '请求失败')
}

export default http
