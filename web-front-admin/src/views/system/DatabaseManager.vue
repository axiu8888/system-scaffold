<template>
  <div class="page db-manager">
    <a-tabs v-model:activeKey="activeTab" class="db-tabs" :tab-bar-style="{ marginBottom: '16px' }" @change="onTabChange">
      <a-tab-pane v-if="canSee('tables')" key="tables" tab="数据表">
        <TableManager />
      </a-tab-pane>

      <a-tab-pane v-if="canSee('views')" key="views" tab="视图">
        <DbViewManager />
      </a-tab-pane>

      <a-tab-pane v-if="canSee('functions')" key="functions" tab="函数">
        <DbFunctionManager />
      </a-tab-pane>

      <a-tab-pane v-if="canSee('field-presets')" key="field-presets" tab="新建表默认字段">
        <TableFieldDefaults />
      </a-tab-pane>
    </a-tabs>
  </div>
</template>

<script setup lang="ts">
import TableManager from './TableManager.vue'
import DbViewManager from './DbViewManager.vue'
import DbFunctionManager from './DbFunctionManager.vue'
import TableFieldDefaults from './TableFieldDefaults.vue'
import { useTabSync } from '@/utils/useTabSync'

/** 各 Tab 作为可单独授权的权限点（menu_type='tab'） */
const { activeTab, canSee, onTabChange } = useTabSync({
  keys: ['tables', 'views', 'functions', 'field-presets'] as const,
  defaultKey: 'tables',
  // 不传权限码则全部可见；需要单独授权时启用：
  perms: {
    tables: 'sys:dyntable:tab:table',
    views: 'sys:dyntable:tab:view',
    functions: 'sys:dyntable:tab:function',
    'field-presets': 'sys:dyntable:tab:fieldpreset',
  },
})
</script>

<style scoped>
.db-manager { padding-top: 4px; }
.db-tabs :deep(.ant-tabs-content) { min-height: 620px; }
</style>
