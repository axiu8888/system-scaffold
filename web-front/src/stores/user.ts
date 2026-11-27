import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getToken, removeToken, setToken } from '@/utils/auth'
import { getUserInfo, login as loginApi, logout as logoutApi } from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref<string | null>(getToken())
  const username = ref('')
  const realname = ref('')
  const loaded = ref(false)

  async function login(payload: { username: string; password: string }) {
    const { data } = await loginApi(payload)
    const result = (data.result ?? data.data) as { token?: string } | undefined
    const next = result?.token
    if (!next) {
      throw new Error('登录成功但未返回 token')
    }
    setToken(next)
    token.value = next
    await fetchProfile()
  }

  async function fetchProfile() {
    if (!token.value) {
      loaded.value = true
      return
    }
    try {
      const { data } = await getUserInfo()
      const info = (data.result ?? data.data) as { username?: string; realname?: string } | undefined
      username.value = info?.username || ''
      realname.value = info?.realname || info?.username || ''
    } catch {
      // 后端未就绪时允许本地浏览架子
      username.value = username.value || 'guest'
      realname.value = realname.value || '访客'
    } finally {
      loaded.value = true
    }
  }

  async function logout() {
    try {
      if (token.value) await logoutApi()
    } catch {
      // ignore
    }
    removeToken()
    token.value = null
    username.value = ''
    realname.value = ''
  }

  return { token, username, realname, loaded, login, fetchProfile, logout }
})
