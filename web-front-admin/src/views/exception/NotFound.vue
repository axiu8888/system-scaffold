<template>
  <div class="not-found">
    <a-result status="404" title="页面不存在" sub-title="请检查地址，或从左侧菜单进入。">
      <template #extra>
        <a-button type="primary" @click="goHome">返回首页</a-button>
      </template>
    </a-result>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()

function goHome() {
  // 回根路径，由路由守卫落到第一个可访问菜单
  router.replace('/')
}
</script>

<style scoped>
.not-found {
  min-height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--app-bg);
}
</style>
