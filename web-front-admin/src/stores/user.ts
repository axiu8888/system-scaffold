import { defineStore } from 'pinia'
import { ref } from 'vue'
import {
  login as loginApi,
  logout as logoutApi,
  getUserPermissionByToken,
  type LoginParams,
  type MenuNode,
  type AuthItem,
} from '@/api/auth'
import { getToken, setToken, setRefreshToken, clearTokens } from '@/utils/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref(getToken())
  const userInfo = ref<Record<string, unknown> | null>(null)
  const permissions = ref<string[]>([])
  const menus = ref<MenuNode[]>([])
  const allAuth = ref<AuthItem[]>([])

  async function login(params: LoginParams) {
    const { data } = await loginApi(params)
    const result = data.result ?? data.data
    const nextToken =
      (result as { token?: string } | undefined)?.token ||
      (data as { token?: string }).token ||
      ''
    if (!nextToken) {
      throw new Error(data.message || data.msg || '登录失败：未返回 token')
    }
    token.value = nextToken
    setToken(nextToken)
    // accessToken 过期后用它续期，续期时后端会轮换 refreshToken
    const nextRefresh = (result as { refreshToken?: string } | undefined)?.refreshToken || ''
    if (nextRefresh) {
      setRefreshToken(nextRefresh)
    }
    if (result && typeof result === 'object' && 'userInfo' in result) {
      userInfo.value = (result as { userInfo?: Record<string, unknown> }).userInfo ?? null
    }
    return data
  }

  async function fetchPermissions() {
    const { data } = await getUserPermissionByToken()
    const result = (data.result ?? data.data) as
      | { menu?: MenuNode[]; auth?: AuthItem[]; allAuth?: AuthItem[] }
      | undefined
    menus.value = result?.menu ?? []
    const authList = result?.auth ?? []
    allAuth.value = authList.map((item) =>
      typeof item === 'string' ? ({ action: item } as AuthItem) : item,
    )
    // 兼容 auth 为 string[] 或 { action }[]
    permissions.value = authList
      .map((item) => (typeof item === 'string' ? item : item?.action))
      .filter((code): code is string => Boolean(code))
    return result
  }

  async function logout() {
    try {
      // 读实时值：accessToken 可能已在续期后换过
      if (getToken()) {
        await logoutApi()
      }
    } catch {
      // ignore logout API errors
    } finally {
      token.value = ''
      userInfo.value = null
      permissions.value = []
      menus.value = []
      allAuth.value = []
      clearTokens()
    }
  }

  function hasAuth(code: string | string[]) {
    const codes = Array.isArray(code) ? code : [code]
    if (!codes.length) return true
    return codes.some((c) => permissions.value.includes(c))
  }

  return {
    token,
    userInfo,
    permissions,
    menus,
    allAuth,
    login,
    fetchPermissions,
    logout,
    hasAuth,
  }
})
