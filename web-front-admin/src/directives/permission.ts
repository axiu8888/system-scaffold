import type { App, Directive } from 'vue'
import { useUserStore } from '@/stores/user'

function checkAuth(el: HTMLElement, value: string | string[] | undefined) {
  if (value == null || value === '') return
  const userStore = useUserStore()
  const ok = userStore.hasAuth(value)
  if (!ok && el.parentNode) {
    el.parentNode.removeChild(el)
  } else if (!ok) {
    el.style.display = 'none'
  }
}

const authDirective: Directive<HTMLElement, string | string[]> = {
  mounted(el, binding) {
    checkAuth(el, binding.value)
  },
  updated(el, binding) {
    checkAuth(el, binding.value)
  },
}

export function setupPermissionDirective(app: App) {
  app.directive('auth', authDirective)
}

export default authDirective
