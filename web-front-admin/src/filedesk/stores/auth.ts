import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { getToken } from '@/utils/auth'
import { useUserStore } from '@/stores/user'

const PERM: Record<string, string> = {
  CREATE_NEW_FOLDER: 'file:folder:add',
  UPLOAD_FILES: 'file:upload',
  DELETE_FILE_OR_FOLDER: 'file:delete',
  RENAME_FILE_OR_FOLDER: 'file:rename',
  DOWNLOAD_FILES: 'file:download',
  MOVE_FILES: 'file:move',
}

/** 网盘页面沿用原按钮名。登录态用管理端 token，权限优先用目录接口返回的 authList。 */
export const useAuthStore = defineStore('filedesk-auth', () => {
  const account = ref('')
  const auth = ref('')
  const synced = ref(false)
  const token = computed(() => getToken())
  const isLogin = computed(() => !!token.value)

  function setSession(_token: string, nextAccount: string, nextAuth: string) {
    account.value = nextAccount || ''
    auth.value = nextAuth || ''
    synced.value = true
  }

  function logout() {
    account.value = ''
    auth.value = ''
    synced.value = false
  }

  function hasAuth(name: string) {
    if (synced.value) {
      return auth.value.split(',').map((s) => s.trim()).includes(name)
    }
    const code = PERM[name]
    if (!code) return false
    return useUserStore().hasAuth(code)
  }

  return { token, account, auth, isLogin, setSession, logout, hasAuth }
})
