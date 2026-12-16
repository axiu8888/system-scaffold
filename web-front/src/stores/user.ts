import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getToken, setToken, setRefreshToken, clearTokens } from '@/utils/auth'
import {
  getUserInfo,
  getUserPermissionByToken,
  login as loginApi,
  logout as logoutApi,
  type AuthItem,
  type MenuNode,
} from '@/api/auth'

/** web 前端在 RBAC 中的端标识，与后台 web_admin 隔离 */
const TARGET_APP = 'web'

export const useUserStore = defineStore('user', () => {
  const token = ref<string | null>(getToken())
  const userInfo = ref<Record<string, unknown> | null>(null)
  const username = ref('')
  const realname = ref('')
  const loaded = ref(false)
  const menus = ref<MenuNode[]>([])
  const permissions = ref<string[]>([])

  async function login(payload: { username: string; password: string }) {
    const { data } = await loginApi({ ...payload, targetApp: TARGET_APP })
    const result = (data.result ?? data.data) as
      | { token?: string; refreshToken?: string; userInfo?: Record<string, unknown> }
      | undefined
    const next = result?.token
    if (!next) {
      throw new Error('登录成功但未返回 token')
    }
    setToken(next)
    token.value = next
    // accessToken 过期后用它续期，续期时后端会轮换 refreshToken
    if (result?.refreshToken) {
      setRefreshToken(result.refreshToken)
    }
    userInfo.value = result?.userInfo ?? null
    await fetchProfile()
    await fetchPermissions()
  }

  async function fetchProfile() {
    // 读实时值：accessToken 可能已在续期后换过
    if (!getToken()) {
      loaded.value = true
      return
    }
    try {
      const { data } = await getUserInfo()
      const info = (data.result ?? data.data) as
        | { username?: string; realname?: string }
        | undefined
      username.value = info?.username || ''
      realname.value = info?.realname || info?.username || ''
      userInfo.value = { ...(userInfo.value || {}), ...(info || {}) }
    } catch {
      // 用户信息拉取失败时保留已有值，不伪造访客身份
    } finally {
      loaded.value = true
    }
  }

  async function fetchPermissions() {
    if (!getToken()) return []
    const { data } = await getUserPermissionByToken()
    const result = (data.result ?? data.data) as
      | { menu?: MenuNode[]; auth?: Array<AuthItem | string> }
      | undefined
    menus.value = result?.menu ?? []
    permissions.value = (result?.auth ?? [])
      .map((item) => (typeof item === 'string' ? item : item?.action))
      .filter((code): code is string => Boolean(code))
    return result
  }

  function hasAuth(code: string | string[]) {
    const codes = Array.isArray(code) ? code : [code]
    if (!codes.length) return true
    return codes.some((c) => permissions.value.includes(c))
  }

  async function logout() {
    try {
      if (getToken()) await logoutApi()
    } catch {
      // ignore
    }
    clearTokens()
    token.value = null
    userInfo.value = null
    username.value = ''
    realname.value = ''
    menus.value = []
    permissions.value = []
  }

  return {
    token,
    userInfo,
    username,
    realname,
    loaded,
    menus,
    permissions,
    login,
    fetchProfile,
    fetchPermissions,
    hasAuth,
    logout,
  }
})
