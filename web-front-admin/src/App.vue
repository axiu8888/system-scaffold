<template>
  <a-config-provider :theme="themeStore.antdConfig" :locale="zhCN">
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
import { useThemeStore } from './stores/theme'

const themeStore = useThemeStore()
</script>
