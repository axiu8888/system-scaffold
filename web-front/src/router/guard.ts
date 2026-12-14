import type { Router } from 'vue-router'
import { getToken } from '@/utils/auth'

/**
 * 路由守卫：与 web-front-admin 一致，除白名单外需要登录。
 * 登录后菜单/权限由后端按 target_app=web 下发（在 BasicLayout 中加载）。
 */
const whiteList = ['/login']

export function setupRouterGuard(router: Router) {
  router.beforeEach((to) => {
    if (to.meta.public || whiteList.includes(to.path)) return true
    if (!getToken()) {
      return { path: '/login', query: { redirect: to.fullPath } }
    }
    return true
  })
}
