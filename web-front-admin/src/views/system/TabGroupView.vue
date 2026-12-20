<template>
  <div class="tab-group-page">
    <!-- a-tabs 只负责 tab 头与 activeKey；内容用 v-show 瞬时切换，避免重影/动画 -->
    <a-tabs v-model:activeKey="activeTab" @change="onTabChange" class="tg-tabs">
      <a-tab-pane v-for="tab in visibleTabs" :key="tab.key" :tab="tab.title" />
    </a-tabs>
    <!-- 内容区：所有 tab 常驻 DOM，v-show 切换；不销毁、不重建 -->
    <div class="tg-stack">
      <div
        v-for="tab in visibleTabs"
        v-show="tab.key === activeTab"
        :key="tab.key"
        class="tg-pane"
      >
        <LogicDataView
          v-if="tab.elementType === 'logic'"
          :code="tab.code || ''"
        />
        <component
          v-else
          :is="resolveTabComponent(tab.component)"
        />
      </div>
    </div>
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
/* tab 头只占自身高度 */
.tg-tabs { flex: none; }
/* antd 自带内容区不用，隐藏（内容在下方自制区，用 v-show 瞬时切换） */
.tg-tabs :deep(.ant-tabs-content-holder) { display: none; }

/* 内容容器：占满剩余高度；每个 pane 铺满、独立滚动。
   v-show 只切 display，瞬时到位，无叠加无动画——干净利落，不重影。 */
.tg-stack { flex: 1; min-height: 0; overflow: hidden; }
.tg-pane { height: 100%; overflow: auto; }
</style>
