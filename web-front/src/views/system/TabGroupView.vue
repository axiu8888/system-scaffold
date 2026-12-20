<template>
  <div class="tab-group-page">
    <a-tabs v-model:activeKey="activeTab" @change="onTabChange" class="tg-tabs">
      <!-- 内容放进 pane 内部：antd 默认不销毁非激活 pane（仅 CSS 隐藏），首次激活才渲染。
           这样切换 Tab 时组件实例被保留，不会重新拉配置/数据，避免明显刷新。 -->
      <a-tab-pane v-for="tab in visibleTabs" :key="tab.key" :tab="tab.title">
        <LogicDataView
          v-if="tab.elementType === 'logic'"
          :code="tab.code || ''"
        />
        <component
          v-else
          :is="resolveTabComponent(tab.component)"
        />
      </a-tab-pane>
    </a-tabs>
    <a-empty v-if="!visibleTabs.length" description="该 Tab 容器尚未配置任何可见的 Tab" />
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { Empty as AEmpty } from 'ant-design-vue'
import LogicDataView from '@/views/logic/LogicDataView.vue'
import { useTabSync } from '@/utils/useTabSync'
import { useUserStore } from '@/stores/user'

interface TabCfg {
  key: string
  title: string
  elementType?: string
  perms?: string
  component?: string
  code?: string
}

const route = useRoute()
const user = useUserStore()
// 当前路由标识：优先取 :code，兼容旧链接的 :id
const routeKey = computed(() => String(route.params.code || route.params.id || ''))
// 菜单节点的可读 code：从 url 取（后端下发的 path 即 /tab-group/{code}），兼容旧的完整路径格式
function nodeCode(n: { id?: string; url?: string; path?: string }): string {
  const raw = String(n.url || n.path || '').trim().replace(/^\/+|\/+$/g, '')
  const last = raw.includes('/') ? raw.slice(raw.lastIndexOf('/') + 1) : raw
  return last || String(n.id || '')
}
// web-front 是静态路由体系：按 code（或旧 id）从后端下发的菜单树里找到 tabgroup 节点，读它的 tabs
function findTabGroup(nodes: typeof user.menus): Record<string, unknown> | undefined {
  const key = routeKey.value
  for (const n of nodes || []) {
    const meta = (n.meta || {}) as Record<string, unknown>
    if (String(meta.elementType || '') === 'tabgroup'
        && (nodeCode(n) === key || String(n.id) === key)) return meta
    const hit = findTabGroup(n.children || [])
    if (hit) return hit
  }
  return undefined
}
const tabs = computed<TabCfg[]>(() => ((findTabGroup(user.menus)?.tabs as TabCfg[] | undefined) || []))

const perms = computed(() => {
  const m: Record<string, string> = {}
  tabs.value.forEach((t) => { if (t.perms) m[t.key] = t.perms })
  return m
})

// Tab 深链 ?tab=<id> + 按权限显隐（复用通用 hook）
const tabKeys = computed(() => tabs.value.map((t) => t.key))
// 传 getter：刷新后菜单树是异步加载的，tabs 会从空变为有值；
// useTabSync 内部用 toValue 解包，keys 变化后 visibleKeys 自动重算、activeTab 自动落到首个 Tab
const { activeTab, visibleKeys, onTabChange } = useTabSync<string>({
  keys: () => tabKeys.value as string[],
  defaultKey: () => tabs.value[0]?.key || '',
  perms: () => perms.value,
})

const visibleTabs = computed(() => tabs.value.filter((t) => visibleKeys.value.includes(t.key)))

// 普通页组件解析：从 views 动态匹配（与 generator.ts 同款）
const viewModules = import.meta.glob('@/views/**/*.vue', { eager: true })
function resolveTabComponent(component?: string) {
  if (!component) return AEmpty
  const normalized = component.replace(/^\/+/, '').replace(/\.vue$/i, '')
  const hit = Object.entries(viewModules).find(([k]) =>
    k.endsWith(`/${normalized}.vue`) || k.endsWith(`/${normalized}/index.vue`))
  return hit ? hit[1] : AEmpty
}
</script>

<style scoped>
.tab-group-page { display: flex; flex-direction: column; height: 100%; min-height: 0; }
.tg-tabs { flex: 1; min-height: 0; display: flex; flex-direction: column; }
/* 让 antd 的 tab 内容区占满剩余高度并可滚动；非激活 pane 由 antd 设为 display:none，实例保留 */
.tg-tabs :deep(.ant-tabs-content-holder) { flex: 1; min-height: 0; overflow: auto; }
.tg-tabs :deep(.ant-tabs-content) { height: 100%; }
.tg-tabs :deep(.ant-tabs-tabpane) { height: 100%; }
</style>
