<template>
  <a-layout class="app-shell">
    <a-layout-sider class="layout-sider" :width="220" theme="light">
      <div class="logo" @click="router.push('/')">
        <span class="logo-mark">{{ brand.shortName }}</span>
        <span class="logo-text">{{ brand.name }}</span>
      </div>
      <a-menu
        v-model:selectedKeys="selectedKeys"
        v-model:openKeys="openKeys"
        mode="inline"
        theme="light"
        :items="menuItems"
        @click="onMenuClick"
      />
    </a-layout-sider>

    <a-layout class="content-layout">
      <a-layout-header class="layout-header">
        <div class="header-title">{{ currentTitle }}</div>
        <div class="user">
          <span v-if="user.realname">{{ user.realname }}</span>
          <a-button v-if="user.token" size="small" @click="onLogout">退出</a-button>
          <a-button v-else size="small" type="primary" @click="router.push('/login')">登录</a-button>
        </div>
      </a-layout-header>
      <a-layout-content class="layout-content">
        <router-view />
      </a-layout-content>
    </a-layout>
  </a-layout>
</template>

<script setup lang="ts">
import { computed, h, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { HomeOutlined } from '@ant-design/icons-vue'
import { useUserStore } from '@/stores/user'
import { renderIcon } from '@/utils/icons'
import { brand } from '@/config/brand'
import type { MenuNode } from '@/api/auth'

const route = useRoute()
const router = useRouter()
const user = useUserStore()

/** 已实现的前端页面：菜单 path -> 展示标题，用于过滤后端下发的菜单 */
const knownPages: Record<string, string> = {
  '/': '首页',
}

/** 逻辑菜单的通用数据页路径前缀：这类路径由后端配置动态生成，不在 knownPages 写死 */
const LOGIC_PATH_PREFIX = '/logic/'

/** 菜单节点是否隐藏（隐藏父级如「前端系统」：自身不进导航，子级提升到当前层） */
function isHiddenMenu(node: MenuNode): boolean {
  return !!(node.meta?.hidden || (node as { hidden?: boolean }).hidden)
}

/** 节点是否是「可点击的叶子页面」：有真实 path（已知静态页 / 逻辑菜单 / Tab容器） */
function isNavigable(node: MenuNode): boolean {
  const path = String(node.path || '')
  return !!knownPages[path] || path.startsWith(LOGIC_PATH_PREFIX) || path.startsWith('/tab-group/')
}

/**
 * 递归构建多级导航（支持任意层级，不再拍平）：
 * - 页面内 Tab（tab）与按钮（button）不进侧边栏
 * - Tab 容器（tabgroup）的 children 是页签，在页面内部渲染，不进侧边栏
 * - 隐藏父级：自身不显示，但保留其子级（提升到当前层），因此「前端系统」下的菜单照常出现
 * - 有子级的目录节点渲染为可展开父菜单；可导航节点即使带子级也可点击
 * - alwaysShow === false 且仅一个可见子级时，父级自动隐藏、子项提升（与后台一致）
 */
function toMenuItems(nodes: MenuNode[]): Array<Record<string, unknown>> {
  const items: Array<Record<string, unknown>> = []
  for (const node of nodes || []) {
    const type = String(node.meta?.elementType || '')
    if (type === 'tab' || type === 'button') continue
    const navigable = isNavigable(node)
    // 目录（不可导航）才有资格折叠子级；tabgroup 的 children 是页签，排除
    const childItems = (type === 'tabgroup' || !node.children?.length)
      ? undefined
      : toMenuItems(node.children)

    const key = String(node.path || '') || String(node.id || '')
    const title = String(node.meta?.title || (node as { title?: string }).title || node.name || key)
    const iconName = String(node.meta?.icon || (node as { icon?: string }).icon || '')

    // 隐藏父级：把子项提升到当前层；若自身可导航也一并保留
    if (isHiddenMenu(node)) {
      if (childItems?.length) items.push(...childItems)
      else if (navigable) items.push(makeItem(key, title, iconName))
      continue
    }
    // alwaysShow === false 且只有一个可见子级：隐藏父级、提升子项
    if (node.meta?.alwaysShow === false && childItems?.length === 1 && !navigable) {
      items.push(...childItems)
      continue
    }
    items.push({
      ...makeItem(key, title, iconName),
      children: childItems?.length ? childItems : undefined,
    })
  }
  return items
}

function makeItem(key: string, title: string, iconName: string): Record<string, unknown> {
  return {
    key,
    label: title,
    title,
    icon: iconName ? renderIcon(iconName) : (key === '/' ? h(HomeOutlined) : undefined),
  }
}

const menuItems = computed<Array<Record<string, unknown>>>(() => {
  const fromServer = toMenuItems(user.menus || [])
  if (fromServer.length) return fromServer
  // 未登录 / 后端未就绪时的静态兜底
  return Object.entries(knownPages).map(([path, title]) => makeItem(path, title, ''))
})

const selectedKeys = ref<string[]>([route.path])
const openKeys = ref<string[]>([])
watch(
  () => route.path,
  (path) => {
    selectedKeys.value = [path]
    // 自动展开当前路由的各级父目录（按 path 前缀逐段拼出父级 key）
    const segments = path.split('/').filter(Boolean)
    const keys: string[] = []
    let acc = ''
    segments.forEach((seg, idx) => {
      if (idx < segments.length - 1) {
        acc += `/${seg}`
        keys.push(acc)
      }
    })
    openKeys.value = keys
  },
  { immediate: true },
)

// 递归拍平菜单项，供顶栏标题按 key 精确查找
function flattenItems(items: Array<Record<string, unknown>>): Array<Record<string, unknown>> {
  const out: Array<Record<string, unknown>> = []
  for (const it of items) {
    out.push(it)
    if (Array.isArray(it.children)) out.push(...flattenItems(it.children as Array<Record<string, unknown>>))
  }
  return out
}

// 顶栏标题：优先用后端下发菜单的名称（逻辑菜单为「设备管理」等，而非写死的「数据列表」）
const currentTitle = computed(() => {
  const fromNav = flattenItems(menuItems.value).find((n) => n.key === route.path)?.title
  return String(fromNav || (route.meta?.title as string) || '首页')
})

// 浏览器标签页标题跟随当前页面标题（逻辑菜单显示真实菜单名，如「设备管理」）
watch(currentTitle, (t) => { if (t) document.title = t }, { immediate: true })

function onMenuClick({ key }: { key: string | number }) {
  const path = String(key)
  // 目录节点用 id 作 key（无 path），点击只展开不跳转
  if (!path.startsWith('/')) return
  if (path && path !== route.path) router.push(path)
}

onMounted(() => {
  user.fetchProfile()
  if (user.token) user.fetchPermissions().catch(() => {})
})

async function onLogout() {
  await user.logout()
  router.push('/login')
}
</script>

<style scoped>
/* 菜单里用户上传的图片图标 */
:deep(.menu-custom-icon) {
  width: 14px;
  height: 14px;
  object-fit: contain;
  display: inline-block;
  vertical-align: middle;
}

.app-shell {
  /* 固定视口高度，外层不滚动；内部区域各自滚动 */
  height: 100vh;
  overflow: hidden;
}

.layout-sider {
  height: 100vh;
  overflow: hidden;
  background: var(--app-panel);
  border-right: 1px solid var(--app-line);
}

/* 侧边栏内容区：logo 固定，菜单内部上下/左右滚动 */
.layout-sider :deep(.ant-layout-sider-children) {
  display: flex;
  flex-direction: column;
  height: 100%;
}
.layout-sider :deep(.ant-menu) {
  flex: 1;
  min-height: 0;
  overflow-x: auto;
  overflow-y: auto;
}

.logo {
  flex: none;
  height: 56px;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 18px;
  border-bottom: 1px solid var(--app-line);
  cursor: pointer;
  white-space: nowrap;
}

.logo-mark {
  width: 28px;
  height: 28px;
  flex: 0 0 28px;
  border-radius: 8px;
  background: var(--app-accent);
  color: #fff;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 700;
}

.logo-text {
  font-size: 15px;
  font-weight: 700;
  letter-spacing: 0.02em;
}

.content-layout {
  display: flex;
  flex-direction: column;
  min-width: 0;
  height: 100vh;
  overflow: hidden;
  background: var(--app-bg);
}

.layout-header {
  flex: none;
  background: var(--app-panel);
  border-bottom: 1px solid var(--app-line);
  height: 56px;
  line-height: 56px;
  padding: 0 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.header-title {
  font-size: 16px;
  font-weight: 600;
}

.user {
  display: flex;
  align-items: center;
  gap: 12px;
  color: var(--app-muted);
  font-size: 14px;
}

.layout-content {
  flex: 1;
  min-height: 0;
  overflow: auto;
  padding: 24px;
}

/* 选中菜单使用项目主题色（teal），而非 antd 默认蓝色 */
.layout-sider :deep(.ant-menu-item-selected) {
  color: var(--app-accent) !important;
  background: var(--app-accent-soft) !important;
}

</style>
