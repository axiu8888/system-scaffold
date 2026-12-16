import axios, {
  type AxiosInstance,
  type AxiosResponse,
  type InternalAxiosRequestConfig,
} from 'axios'
import { getToken, clearTokens } from './auth'
import { isAuthFailed, renewSession } from './session'

export interface ApiResult<T = unknown> {
  success?: boolean
  code?: number | string
  message?: string
  msg?: string
  result?: T
  data?: T
}

/** 带续期标记的请求配置：同一个请求最多续期一次，避免无限重放 */
type RetryableConfig = InternalAxiosRequestConfig & { __renewed?: boolean }

const request: AxiosInstance = axios.create({
  baseURL: '/api',
  timeout: 15000,
})

request.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const token = getToken()
    if (token) {
      config.headers.set('Authorization', `Bearer ${token}`)
    }
    return config
  },
  (error) => Promise.reject(error),
)

request.interceptors.response.use(
  async (response: AxiosResponse<ApiResult>) => {
    const res = response.data
    const config = response.config as RetryableConfig
    if (isAuthFailed(response.status, res)) {
      // accessToken 失效：先用 refreshToken 续期，成功就重放原请求
      if (canRenew(config) && !config.__renewed && (await renewSession())) {
        config.__renewed = true
        // 请求拦截器会带上刚换好的 accessToken
        return request(config)
      }
      handleUnauthorized()
      return Promise.reject(new Error(res?.message || res?.msg || '未登录或登录已过期'))
    }
    // 业务失败也抛出，方便页面捕获；不在这里弹 message，避免启动阶段白屏
    if (res && res.success === false) {
      return Promise.reject(new Error(res.message || res.msg || '请求失败'))
    }
    return response
  },
  async (error) => {
    const config = error?.config as RetryableConfig | undefined
    const status = error?.response?.status
    const body = error?.response?.data
    if (isAuthFailed(status, body) && config && canRenew(config) && !config.__renewed) {
      if (await renewSession()) {
        config.__renewed = true
        return request(config)
      }
    }
    if (isAuthFailed(status, body)) {
      handleUnauthorized()
    }
    return Promise.reject(error)
  },
)

/**
 * 登录 / 刷新接口本身不参与续期：
 * 登录失败是「账号密码错误」，不是会话失效；刷新接口失败则直接退出登录。
 */
function canRenew(config?: { url?: string }): boolean {
  const url = config?.url || ''
  return !url.includes('/sys/login') && !url.includes('/sys/token/refresh')
}

let redirecting = false

function handleUnauthorized() {
  if (redirecting) return
  redirecting = true
  clearTokens()
  const base = import.meta.env.BASE_URL
  const fullPath = window.location.pathname + window.location.search
  // 记录去掉部署前缀后的应用内路径，避免登录页 router 跳转时重复前缀
  const appPath = fullPath.startsWith(base) ? fullPath.slice(base.length - 1) : fullPath
  const redirect = encodeURIComponent(appPath)
  // 用 hash 外的正常路由跳转，避免整页异常打断 Vue
  window.location.replace(`${base}login?redirect=${redirect}`)
  setTimeout(() => {
    redirecting = false
  }, 2000)
}

export default request
