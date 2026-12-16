const TOKEN_KEY = 'admin_ACCESS_TOKEN'
const REFRESH_TOKEN_KEY = 'admin_REFRESH_TOKEN'

/**
 * 登录态放 sessionStorage：只对「当前标签页」有效，关掉标签页即失效，
 * 更贴近「当前登录」的语义，也不会把 token 长期留在磁盘上。
 *
 * 偏好类数据（记住账号、网盘目录、阅读器主题、音量等）仍然留在 localStorage，
 * 它们是设置而不是会话，不需要跟着标签页一起销毁。
 */
function storage(): Storage {
  return window.sessionStorage
}

/**
 * 一次性迁移：早期版本把 token 放在 localStorage。
 * 搬到 sessionStorage 并清掉 localStorage 里的残留，避免旧 token 长期留在磁盘上。
 *
 * 放在模块顶层执行，保证在任何模块读 token 之前就完成迁移
 * （stores/user.ts 在模块作用域里就会调 getToken()，晚一步就会读到空值）。
 */
function migrateLegacyTokens() {
  for (const key of [TOKEN_KEY, REFRESH_TOKEN_KEY]) {
    const legacy = localStorage.getItem(key)
    if (!legacy) continue
    if (!storage().getItem(key)) {
      storage().setItem(key, legacy)
    }
    localStorage.removeItem(key)
  }
}
migrateLegacyTokens()

export function getToken(): string {
  return storage().getItem(TOKEN_KEY) || ''
}

export function setToken(token: string): void {
  storage().setItem(TOKEN_KEY, token)
}

export function removeToken(): void {
  storage().removeItem(TOKEN_KEY)
}

/** accessToken 过期后用它换新的 token */
export function getRefreshToken(): string {
  return storage().getItem(REFRESH_TOKEN_KEY) || ''
}

export function setRefreshToken(token: string): void {
  storage().setItem(REFRESH_TOKEN_KEY, token)
}

export function removeRefreshToken(): void {
  storage().removeItem(REFRESH_TOKEN_KEY)
}

/** 清掉整套登录凭证（accessToken + refreshToken） */
export function clearTokens(): void {
  removeToken()
  removeRefreshToken()
}
