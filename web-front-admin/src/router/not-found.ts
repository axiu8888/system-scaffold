import type { RouteRecordRaw } from 'vue-router'

/** 必须在动态路由之后注册，否则刷新 /system/xxx 会先命中 404 */
export const notFoundRoute: RouteRecordRaw = {
  path: '/:pathMatch(.*)*',
  name: 'NotFound',
  component: () => import('@/views/exception/NotFound.vue'),
  meta: { title: '页面不存在' },
}
