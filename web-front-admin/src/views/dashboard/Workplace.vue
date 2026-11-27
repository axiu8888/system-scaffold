<template>
  <div class="workplace page">
    <h2 class="title">欢迎使用前后端管理系统</h2>
    <p class="desc">请从左侧菜单进入组织、用户、角色、权限等系统管理功能。</p>

    <div class="stats">
      <div class="stat">
        <span class="label">当前用户</span>
        <strong>{{ displayName }}</strong>
      </div>
      <div class="stat">
        <span class="label">权限数量</span>
        <strong>{{ userStore.permissions.length }}</strong>
      </div>
      <div class="stat">
        <span class="label">菜单数量</span>
        <strong>{{ userStore.menus.length }}</strong>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const displayName = computed(() => {
  const info = userStore.userInfo
  if (!info) return '管理员'
  return String(info.realname || info.username || '管理员')
})
</script>

<style scoped>
.workplace {
  max-width: 880px;
}

.title {
  margin: 0;
  font-size: 22px;
  font-weight: 600;
  color: var(--app-ink);
}

.desc {
  margin: 8px 0 24px;
  color: var(--app-muted);
  font-size: 14px;
}

.stats {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
}

.stat {
  padding: 16px;
  border: 1px solid var(--app-line);
  border-radius: 8px;
  background: #fafbfc;
}

.stat .label {
  display: block;
  margin-bottom: 8px;
  color: var(--app-muted);
  font-size: 13px;
}

.stat strong {
  font-size: 22px;
  font-weight: 600;
  color: var(--app-ink);
}

@media (max-width: 768px) {
  .stats {
    grid-template-columns: 1fr;
  }
}
</style>
