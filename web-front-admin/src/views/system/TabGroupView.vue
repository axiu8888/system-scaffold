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

interface TabCfg {
  key: string
  title: string
  elementType?: string
  perms?: string
  component?: string
  code?: string
}

const route = useRoute()
const tabs = computed<TabCfg[]>(() => ((route.meta?.tabs as TabCfg[] | undefined) || []))

const perms = computed(() => {
  const m: Record<string, string> = {}
  tabs.value.forEach((t) => { if (t.perms) m[t.key] = t.perms })
  return m
})

// Tab 深链 ?tab=<id> + 按权限显隐（复用通用 hook）
const tabKeys = computed(() => tabs.value.map((t) => t.key))
// 传 getter：Tab 数据异步到位后 keys 变化，hook 内 visibleKeys 自动重算、activeTab 自动落到首个 Tab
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
