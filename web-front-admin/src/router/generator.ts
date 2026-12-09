import type { RouteRecordRaw } from 'vue-router'
import type { MenuNode } from '@/api/auth'
import BasicLayout from '@/layouts/BasicLayout.vue'
import RouteView from '@/layouts/RouteView.vue'
import { isHttpUrl } from '@/utils/menu-open'

const viewModules = import.meta.glob('../views/**/*.vue')

const layoutMap: Record<string, unknown> = {
  BasicLayout,
  RouteView,
  Layout: BasicLayout,
  ParentView: RouteView,
}

function resolveComponent(component?: string) {
  if (!component) return RouteView
  if (layoutMap[component]) return layoutMap[component]

  const normalized = component
    .replace(/^\/+/, '')
    .replace(/\.vue$/i, '')

  const candidates = [
    `../views/${normalized}.vue`,
    `../views/${normalized}/index.vue`,
  ]

  for (const key of candidates) {
    if (viewModules[key]) return viewModules[key]
  }

  // fuzzy match by trailing path
  const matched = Object.keys(viewModules).find((key) =>
    key.endsWith(`/${normalized}.vue`) || key.endsWith(`/${normalized}/index.vue`),
  )
  if (matched) return viewModules[matched]

  console.warn(`[generator] 未找到组件: ${component}`)
  return RouteView
}

function isExternalMenu(node: MenuNode): boolean {
  return !!(
    node.internalOrExternal ||
    node.meta?.internalOrExternal ||
    node.meta?.link
  )
}

function buildRoute(node: MenuNode): RouteRecordRaw | null {
  // 外链跳转不注册路由
  if (isExternalMenu(node) && isHttpUrl(String(node.path || node.meta?.link || ''))) {
    return null
  }

  // 兼容后端实体字段 url，以及前端约定 path
  let path = (node.path || (node as { url?: string }).url || '').toString()
  if (!path || path === '1' || path === '0') return null

  const frameSrc =
    (typeof node.meta?.frameSrc === 'string' && node.meta.frameSrc) ||
    (isHttpUrl(path) ? path : '')

  // http 地址且非外链 → 内嵌 iframe
  if (isHttpUrl(path) && !isExternalMenu(node)) {
    path = `/iframe/${node.id || encodeURIComponent(path)}`
  }

  const routeName =
    String(node.id || '') ||
    path.replace(/\//g, '-').replace(/^-/, '') ||
    String(node.name || Math.random())

  const hasChildren = Array.isArray(node.children) && node.children.length > 0
  const layoutOnly = String(node.route ?? '') === '0' || node.component === 'RouteView'
  const componentName = frameSrc ? 'system/Iframe' : (node.component as string | undefined)

  const route = {
    path,
    name: routeName,
    meta: {
      ...(node.meta || {}),
      title: node.meta?.title || (node as { title?: string }).title || node.name,
      icon: node.meta?.icon || (node as { icon?: string }).icon,
      keepAlive: node.meta?.keepAlive,
      hidden: layoutOnly || node.meta?.hidden || (node as { hidden?: boolean }).hidden,
      ...(frameSrc ? { frameSrc } : {}),
    },
    component: layoutOnly && !frameSrc ? RouteView : resolveComponent(componentName),
  } as RouteRecordRaw

  if (node.redirect && !isHttpUrl(String(node.redirect))) {
    route.redirect = node.redirect
  }

  if (hasChildren) {
    route.children = generateRoutes(node.children!)
    if (!node.component && !frameSrc) {
      route.component = RouteView
    }
  }

  return route
}

export function generateRoutes(menus: MenuNode[]): RouteRecordRaw[] {
  const routes: RouteRecordRaw[] = []
  for (const node of menus) {
    const route = buildRoute(node)
    if (route) routes.push(route)
  }
  return routes
}
