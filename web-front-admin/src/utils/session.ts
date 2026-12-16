import axios from 'axios'
import { getRefreshToken, setRefreshToken, setToken } from './auth'

/** 从统一响应体（R）或网盘响应体（{code,message,data}）里取业务码 */
function bodyCode(body: unknown): number | string | undefined {
  if (!body || typeof body !== 'object') return undefined
  return (body as { code?: number | string }).code
}

/**
 * accessToken 是否被服务端拒绝。
 *
 * - HTTP 401：token 缺失 / 非法 / 过期
 * - HTTP 403：只有响应体不是统一响应体时才算会话失效；
 *   带 code=403 的统一响应体是「已登录但权限不足」，不该把用户踢下线
 */
export function isTokenRejected(status?: number, body?: unknown): boolean {
  const code = bodyCode(body)
  if (status === 401) return true
  if (status === 403) return !(code === 403 || code === '403')
  return false
}

/** 认证是否失效（含业务体 code=401 的情况） */
export function isAuthFailed(status?: number, body?: unknown): boolean {
  const code = bodyCode(body)
  if (code === 401 || code === '401') return true
  return isTokenRejected(status, body)
}

/**
 * 用 refreshToken 换新的 accessToken。
 *
 * - 并发请求同时 401 时只发一次刷新请求，其余请求等待同一次结果
 * - 后端每次刷新都会轮换 refreshToken，一并写回
 * - 失败时 reject（没有 refreshToken，或它本身也已过期），由调用方退出登录
 */
let pending: Promise<string> | null = null

export function refreshAccessToken(): Promise<string> {
  if (pending) return pending
  const refresh = getRefreshToken()
  if (!refresh) return Promise.reject(new Error('没有可用的刷新令牌'))

  pending = axios
    .get('/api/sys/token/refresh', { params: { refresh }, timeout: 10000 })
    .then((res) => {
      const data = res.data as {
        success?: boolean
        message?: string
        result?: { token?: string; refreshToken?: string }
        data?: { token?: string; refreshToken?: string }
      }
      const result = data?.result ?? data?.data
      const token = result?.token || ''
      if (!token) {
        throw new Error(data?.message || '刷新令牌失败')
      }
      setToken(token)
      if (result?.refreshToken) setRefreshToken(result.refreshToken)
      return token
    })
    .finally(() => {
      pending = null
    })
  return pending
}

/** 续期成功返回 true，失败返回 false */
export async function renewSession(): Promise<boolean> {
  try {
    await refreshAccessToken()
    return true
  } catch {
    return false
  }
}
