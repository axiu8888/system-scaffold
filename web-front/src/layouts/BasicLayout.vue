<template>
  <a-layout class="app-shell">
    <a-layout-sider class="layout-sider" :width="220" theme="light">
      <div class="logo" @click="router.push('/')">
        <span class="logo-mark">前</span>
        <span class="logo-text">前后端管理系统</span>
      </div>
      <a-menu
        v-model:selectedKeys="selectedKeys"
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
import { computed, h, onMounted, ref, watch, type Component } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { AppstoreOutlined, HomeOutlined, TeamOutlined } from '@ant-design/icons-vue'
import { useUserStore } from '@/stores/user'
import { renderIcon } from '@/utils/icons'
import type { MenuNode } from '@/api/auth'

const route = useRoute()
const router = useRouter()
const user = useUserStore()

/** 已实现的前端页面：菜单 path -> 展示标题，用于过滤后端下发的菜单 */
const knownPages: Record<string, string> = {
  '/': '首页',
  '/patient': '患者管理',
}

/** 页面图标（按 path 映射，未配置时用通用图标） */
const pageIcons: Record<string, Component> = {
  '/': HomeOutlined,
  '/patient': TeamOutlined,
}

/** 逻辑菜单的通用数据页路径前缀：这类路径由后端配置动态生成，不在 knownPages 写死 */
const LOGIC_PATH_PREFIX = '/logic/'

/** 递归收集导航：穿过「前端系统」等隐藏父级取子项；隐藏节点与页面内 Tab 本身不进导航 */
function collectNav(nodes: MenuNode[]): MenuNode[] {
  const result: MenuNode[] = []
  for (const node of nodes || []) {
    const path = String(node.path || '')
    const isTab = node.meta?.elementType === 'tab'
    const isTabGroup = node.meta?.elementType === 'tabgroup'
    // 已知静态页 或 动态逻辑菜单（/logic/*）或 Tab容器（/tab-group/*）都可进导航
    const known = !!knownPages[path] || path.startsWith(LOGIC_PATH_PREFIX) || path.startsWith('/tab-group/')
    if (!isTab && !node.meta?.hidden && known) result.push(node)
    // Tab 容器的 children 在页面内部渲染，不进侧边栏
    if (node.children?.length && !isTabGroup) result.push(...collectNav(node.children))
  }
  return result
}

const navItems = computed(() => {
  const fromServer = collectNav(user.menus || []).map((n) => {
    const path = String(n.path || '/')
    const iconName = String(n.meta?.icon || (n as { icon?: string }).icon || '')
    return {
      path,
      title: n.meta?.title || n.name || knownPages[path] || '',
      icon: iconName ? renderIcon(iconName) : undefined,
    }
  })
  if (fromServer.length) return fromServer
  // 未登录 / 后端未就绪时的静态兜底
  return Object.entries(knownPages).map(([path, title]) => ({ path, title, icon: undefined }))
})

const menuItems = computed(() =>
  navItems.value.map((item) => ({
    key: item.path,
    label: item.title,
    icon: item.icon || h(pageIcons[item.path] || AppstoreOutlined),
  })),
)

const selectedKeys = ref<string[]>([route.path])
watch(
  () => route.path,
  (path) => {
    selectedKeys.value = [path]
  },
  { immediate: true },
)

// 顶栏标题：优先用后端下发菜单的名称（逻辑菜单为「设备管理」等，而非写死的「数据列表」）
const currentTitle = computed(() => {
  const fromNav = navItems.value.find((n) => n.path === route.path)?.title
  return fromNav || (route.meta?.title as string) || '首页'
})

// 浏览器标签页标题跟随当前页面标题（逻辑菜单显示真实菜单名，如「设备管理」）
watch(currentTitle, (t) => { if (t) document.title = t }, { immediate: true })

function onMenuClick({ key }: { key: string | number }) {
  const path = String(key)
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
