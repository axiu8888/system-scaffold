<template>
  <a-config-provider :theme="theme" :locale="zhCN">
    <router-view v-slot="{ Component }">
      <template v-if="Component">
        <Suspense>
          <component :is="Component" />
          <template #fallback>
            <div class="boot-fallback">页面加载中…</div>
          </template>
        </Suspense>
      </template>
      <div v-else class="boot-fallback">页面加载中…</div>
    </router-view>
  </a-config-provider>
</template>

<script setup lang="ts">
import zhCN from 'ant-design-vue/es/locale/zh_CN'

const theme = {
  token: {
    colorPrimary: '#2563eb',
    colorInfo: '#2563eb',
    colorSuccess: '#16a34a',
    colorWarning: '#d97706',
    colorError: '#dc2626',
    colorTextBase: '#1e293b',
    colorBorder: '#e2e8f0',
    colorBgLayout: '#f3f5f9',
    borderRadius: 8,
    borderRadiusLG: 12,
    fontSize: 14,
    controlHeight: 34,
    fontFamily: "'IBM Plex Sans', 'PingFang SC', 'Microsoft YaHei', sans-serif",
  },
  components: {
    Table: {
      headerBg: '#f8fafc',
      headerColor: '#475569',
      headerSplitColor: 'transparent',
      rowHoverBg: '#f1f5ff',
      borderColor: '#eef1f6',
      cellPaddingBlock: 12,
    },
    Modal: {
      titleFontSize: 16,
      titleColor: '#0f172a',
      headerBg: '#ffffff',
    },
    Form: {
      labelColor: '#475569',
      verticalLabelPadding: '0 0 6px',
    },
    Button: {
      fontWeight: 500,
      primaryShadow: '0 2px 6px rgba(37, 99, 235, 0.24)',
    },
    Input: {
      activeShadow: '0 0 0 3px rgba(37, 99, 235, 0.1)',
    },
  },
}
</script>
