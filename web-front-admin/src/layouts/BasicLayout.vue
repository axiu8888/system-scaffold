<template>
  <a-layout class="basic-layout">
    <a-layout-sider
      v-model:collapsed="collapsed"
      collapsible
      theme="dark"
      :width="220"
      class="layout-sider"
    >
      <div class="logo">
        <span v-if="!collapsed">{{ brand.name }}</span>
        <span v-else>{{ brand.shortName }}</span>
      </div>
      <a-menu
        v-model:selectedKeys="selectedKeys"
        v-model:openKeys="openKeys"
        theme="dark"
        mode="inline"
        :items="menuItems"
        @click="onMenuClick"
      />
    </a-layout-sider>

    <a-layout class="main-area">
      <a-layout-header class="layout-header">
        <div class="header-left">
          <a-breadcrumb>
            <a-breadcrumb-item v-for="item in breadcrumbs" :key="item">
              {{ item }}
            </a-breadcrumb-item>
          </a-breadcrumb>
        </div>
        <div class="header-right">
          <a-dropdown>
            <a class="user-trigger" @click.prevent>
              <UserOutlined />
              <span class="username">{{ displayName }}</span>
            </a>
            <template #overlay>
              <a-menu>
                <a-menu-item key="logout" @click="handleLogout">
                  <LogoutOutlined />
                  退出登录
                </a-menu-item>
              </a-menu>
            </template>
          </a-dropdown>
        </div>
      </a-layout-header>

      <a-layout-content class="layout-content">
        <router-view />
      </a-layout-content>
    </a-layout>
  </a-layout>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { UserOutlined, LogoutOutlined } from '@ant-design/icons-vue'
import { useUserStore } from '@/stores/user'
import { usePermissionStore } from '@/stores/permission'
import type { MenuNode } from '@/api/auth'
import { renderIcon } from '@/utils/icons'
import { iframeRoutePath, isHttpUrl } from '@/utils/menu-open'
import { brand } from '@/config/brand'

const collapsed = ref(false)
const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const permissionStore = usePermissionStore()

const selectedKeys = ref<string[]>([])
const openKeys = ref<string[]>([])

const displayName = computed(() => {
  const info = userStore.userInfo
  if (!info) return '管理员'
  return String(info.realname || info.username || '管理员')
})

const breadcrumbs = computed(() => {
  return route.matched
    .filter((r) => !r.meta?.hidden)
    .map((r) => (r.meta?.title as string) || '')
    .filter(Boolean)
})

// 浏览器标签页标题跟随当前菜单名（动态路由 meta.title 即菜单名，逻辑菜单也是真实名称）。
// 仅在有标题且非隐藏路由时同步，避免覆盖 filedesk 等自行按文件名设置标题的详情页。
watch(
  () => ({ title: route.meta?.title, hidden: route.meta?.hidden }),
  ({ title, hidden }) => { if (!hidden && title) document.title = String(title) },
  { immediate: true },
)

function resolveMenuKey(node: MenuNode): string {
  const raw = String(node.path || (node as { url?: string }).url || '')
  const external = !!(node.internalOrExternal || node.meta?.internalOrExternal || node.meta?.link)
  const link = String(node.meta?.link || raw)
  if (external && isHttpUrl(link)) return link
  if (isHttpUrl(raw) && !external) return iframeRoutePath(node.id)
  if (node.component === 'system/Iframe' || node.meta?.frameSrc) {
    return raw.startsWith('/iframe/') ? raw : iframeRoutePath(node.id)
  }
  return raw || String(node.id || '')
}

function isHiddenMenu(node: MenuNode): boolean {
  return !!(node.meta?.hidden || (node as { hidden?: boolean }).hidden)
}

function toMenuItems(nodes: MenuNode[]): Array<Record<string, unknown>> {
  const items: Array<Record<string, unknown>> = []
  for (const node of nodes) {
    const type = String(node.meta?.elementType || '')
    if (type === 'tab' || type === 'button') continue
    // Tab 容器的 children 是 Tab 页签，在页面内部渲染，不进侧边栏
    const children = type === 'tabgroup' ? undefined : (node.children?.length ? toMenuItems(node.children) : undefined)
    // 隐藏的一级目录（如系统管理）不出现在侧边栏，子菜单提升到当前层级
    if (isHiddenMenu(node)) {
      if (children?.length) items.push(...children)
      continue
    }
    // alwaysShow === false 且只有一个可见子菜单时，自动隐藏父级、子项提升
    // undefined / true 维持原样（显示父级），避免旧数据导致菜单结构突变
    if (node.meta?.alwaysShow === false && children?.length === 1) {
      items.push(...children)
      continue
    }
    const key = resolveMenuKey(node)
    const title = String(node.meta?.title || (node as { title?: string }).title || node.name || key)
    const iconName = String(node.meta?.icon || (node as { icon?: string }).icon || '')
    items.push({
      key: key || node.id || title,
      label: title,
      title,
      icon: iconName ? renderIcon(iconName) : undefined,
      children: children?.length ? children : undefined,
    })
  }
  return items
}

const menuItems = computed(() => toMenuItems(userStore.menus))

watch(
  () => route.path,
  (path) => {
    selectedKeys.value = [path]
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

function onMenuClick({ key }: { key: string | number }) {
  const path = String(key)
  if (!path) return
  if (isHttpUrl(path)) {
    window.open(path, '_blank', 'noopener,noreferrer')
    return
  }
  if (path !== route.path) {
    router.push(path)
  }
}

async function handleLogout() {
  await userStore.logout()
  permissionStore.reset()
  router.replace('/login')
}
</script>

<style scoped>
.basic-layout {
  /* 固定视口高度，外层不滚动；内部区域各自滚动 */
  height: 100vh;
  overflow: hidden;
}

/* 右侧主区域：header 固定，content 内部滚动 */
.main-area {
  display: flex;
  flex-direction: column;
  min-width: 0;
  height: 100vh;
  overflow: hidden;
}

.layout-sider {
  height: 100vh;
  overflow: hidden;
  background: var(--app-sider) !important;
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

.layout-sider :deep(.ant-layout-sider-trigger) {
  background: #0f141a;
}

.logo {
  height: 56px;
  margin: 0 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 0.04em;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.layout-header {
  flex: none;
  background: var(--app-surface);
  padding: 0 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 56px;
  line-height: 56px;
  border-bottom: 1px solid var(--app-line);
}

.header-right {
  display: flex;
  align-items: center;
}

.user-trigger {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  color: var(--app-ink);
}

.username {
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.layout-content {
  flex: 1;
  min-height: 0;
  margin: 16px;
  padding: 20px;
  background: var(--app-surface);
  overflow: auto;
  border: 1px solid var(--app-line);
  border-radius: var(--app-radius);
}

:deep(.menu-custom-icon) {
  width: 14px;
  height: 14px;
  object-fit: contain;
  display: inline-block;
  vertical-align: middle;
}

</style>
