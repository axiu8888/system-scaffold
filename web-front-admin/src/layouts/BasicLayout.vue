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
        <span v-if="!collapsed">系统管理</span>
        <span v-else>系统</span>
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

    <a-layout>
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
    // children 是过滤掉 button/tab/隐藏项后的可见子菜单，计数以它为准
    const children = node.children?.length ? toMenuItems(node.children) : undefined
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

const menuItems = computed(() => {
  const fromStore = toMenuItems(userStore.menus)
  if (fromStore.length) return fromStore
  return [
    {
      key: '/dashboard/workplace',
      label: '工作台',
      title: '工作台',
      icon: renderIcon('dashboard'),
    },
  ]
})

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
  min-height: 100%;
}

.layout-sider {
  background: var(--app-sider) !important;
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
  margin: 16px;
  padding: 20px;
  background: var(--app-surface);
  min-height: 280px;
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
