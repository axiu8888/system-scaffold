import axios, {
  type AxiosInstance,
  type AxiosResponse,
  type InternalAxiosRequestConfig,
} from 'axios'
import { getToken, removeToken } from './auth'

export interface ApiResult<T = unknown> {
  success?: boolean
  code?: number | string
  message?: string
  msg?: string
  result?: T
  data?: T
}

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
  (response: AxiosResponse<ApiResult>) => {
    const res = response.data
    const code = res?.code
    if (code === 401 || code === '401') {
      handleUnauthorized()
      return Promise.reject(new Error(res.message || res.msg || '未登录或登录已过期'))
    }
    // 业务失败也抛出，方便页面捕获；不在这里弹 message，避免启动阶段白屏
    if (res && res.success === false) {
      return Promise.reject(new Error(res.message || res.msg || '请求失败'))
    }
    return response
  },
  (error) => {
    const status = error?.response?.status
    if (status === 401) {
      handleUnauthorized()
    }
    return Promise.reject(error)
  },
)

let redirecting = false

function handleUnauthorized() {
  if (redirecting) return
  redirecting = true
  removeToken()
  const redirect = encodeURIComponent(window.location.pathname + window.location.search)
  // 用 hash 外的正常路由跳转，避免整页异常打断 Vue
  window.location.replace(`/login?redirect=${redirect}`)
  setTimeout(() => {
    redirecting = false
  }, 2000)
}

export default request
