import type { Pinia } from 'pinia'
import type { Router } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { usePermissionStore } from '@/stores/permission'
import { generateRoutes } from './generator'
import { notFoundRoute } from './not-found'
import { getToken } from '@/utils/auth'

const whiteList = ['/login']

export function setupRouterGuard(router: Router, pinia: Pinia) {
  router.beforeEach(async (to, _from, next) => {
    const token = getToken()
    const userStore = useUserStore(pinia)
    const permissionStore = usePermissionStore(pinia)

    // 未登录：只放行白名单，其余进登录页（避免空白）
    if (!token) {
      if (whiteList.includes(to.path) || to.meta?.public === true) {
        next()
        return
      }
      next({ path: '/login', query: { redirect: to.fullPath } })
      return
    }

    // 已登录访问登录页 → 进首页
    if (to.path === '/login') {
      next({ path: '/' })
      return
    }

    // 已登录但尚未注入动态路由
    if (!permissionStore.routesAdded) {
      try {
        if (!userStore.menus.length) {
          await userStore.fetchPermissions()
        }
        const dynamicRoutes = generateRoutes(userStore.menus)
        dynamicRoutes.forEach((route) => {
          router.addRoute('Root', route)
        })
        // 404 放在动态路由之后，刷新深链才不会被 catch-all 吃掉
        if (!router.hasRoute('NotFound')) {
          router.addRoute(notFoundRoute)
        }
        permissionStore.setRoutesAdded(true)

        // 不能 next({ ...to })：刷新时 to.name 可能已是旧匹配，会再次落到错误页
        // 只用 path 重新进入，让路由表按最新规则解析
        const resolved = router.resolve(to.fullPath)
        if (!resolved.matched.length || resolved.name === 'NotFound') {
          next({ path: '/dashboard/workplace', replace: true })
        } else {
          next({
            path: to.path,
            query: to.query,
            hash: to.hash,
            replace: true,
          })
        }
      } catch (error) {
        console.error('加载权限失败', error)
        permissionStore.reset()
        try {
          await userStore.logout()
        } catch {
          // ignore
        }
        next({ path: '/login', query: { redirect: to.fullPath } })
      }
      return
    }

    next()
  })
}
