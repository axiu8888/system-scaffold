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
import { antdTheme } from './config/brand'

// 主题色/圆角/字体统一在 src/config/brand.ts 配置，改一处全站生效
const theme = antdTheme
</script>
