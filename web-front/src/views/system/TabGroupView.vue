<template>
  <div class="tab-group-page">
    <a-tabs v-model:activeKey="activeTab" @change="onTabChange" class="tg-tabs">
      <a-tab-pane v-for="tab in visibleTabs" :key="tab.key" :tab="tab.title" />
    </a-tabs>
    <div class="tg-content">
      <template v-if="currentTab">
        <!-- 逻辑菜单 Tab：内嵌通用数据页 -->
        <LogicDataView
          v-if="currentTab.elementType === 'logic'"
          :key="currentTab.key"
          :code="currentTab.code || ''"
        />
        <!-- 普通页面 Tab：按 component 动态渲染 -->
        <component
          v-else
          :is="resolveTabComponent(currentTab.component)"
          :key="currentTab.key"
        />
      </template>
      <a-empty v-else description="该 Tab 容器尚未配置任何可见的 Tab" />
    </div>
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
// web-front 是静态路由体系：按当前路由 id 从后端下发的菜单树里找到 tabgroup 节点，读它的 tabs
function findTabGroup(nodes: typeof user.menus): Record<string, unknown> | undefined {
  for (const n of nodes || []) {
    const meta = (n.meta || {}) as Record<string, unknown>
    if (String(meta.elementType || '') === 'tabgroup' && String(n.id) === String(route.params.id)) return meta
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
const { activeTab, visibleKeys, onTabChange } = useTabSync<string>({
  keys: tabKeys.value as string[],
  defaultKey: tabs.value[0]?.key || '',
  perms: perms.value,
})

const visibleTabs = computed(() => tabs.value.filter((t) => visibleKeys.value.includes(t.key)))
const currentTab = computed(() => visibleTabs.value.find((t) => t.key === activeTab.value))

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
.tg-tabs { flex: none; }
.tg-content { flex: 1; min-height: 0; overflow: auto; }
</style>
