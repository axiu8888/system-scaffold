<template>
  <div class="page db-manager">
    <a-tabs v-model:activeKey="activeTab" class="db-tabs" :tab-bar-style="{ marginBottom: '16px' }" @change="onTabChange">
      <a-tab-pane v-if="canSee('tables')" key="tables" tab="数据表">
        <TableManager />
      </a-tab-pane>

      <a-tab-pane v-if="canSee('field-presets')" key="field-presets" tab="新建表默认字段">
        <TableFieldDefaults />
      </a-tab-pane>

      <!-- 预留：后续可在此新增「数据库实例」「备份恢复」等 Tab，例如
      <a-tab-pane key="instances" tab="数据库实例">
        <DbInstanceList />
      </a-tab-pane>
      -->
    </a-tabs>
  </div>
</template>

<script setup lang="ts">
import TableManager from './TableManager.vue'
import TableFieldDefaults from './TableFieldDefaults.vue'
import { useTabSync } from '@/utils/useTabSync'

/** 各 Tab 作为可单独授权的权限点（menu_type='tab'） */
const { activeTab, canSee, onTabChange } = useTabSync({
  keys: ['tables', 'field-presets'] as const,
  defaultKey: 'tables',
  // 不传权限码则全部可见；需要单独授权时启用：
  perms: {
    tables: 'sys:dyntable:tab:table',
    'field-presets': 'sys:dyntable:tab:fieldpreset',
  },
})
</script>

<style scoped>
.db-manager { padding-top: 4px; }
.db-tabs :deep(.ant-tabs-content) { min-height: 620px; }
</style>
