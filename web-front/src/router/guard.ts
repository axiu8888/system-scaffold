import type { Router } from 'vue-router'
import { getToken } from '@/utils/auth'

/** 开发架子阶段：无 token 也可浏览页面；接好登录后改为强制跳转 */
const ENFORCE_AUTH = false

export function setupRouterGuard(router: Router) {
  router.beforeEach((to) => {
    if (to.meta.public || !ENFORCE_AUTH) return true
    if (!getToken() && to.path !== '/login') {
      return { path: '/login', query: { redirect: to.fullPath } }
    }
    return true
  })
}
