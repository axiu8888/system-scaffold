<template>
  <div class="app-shell">
    <header class="topbar">
      <div class="brand" @click="router.push('/')">前后端管理系统</div>
      <nav class="nav">
        <RouterLink to="/">首页</RouterLink>
      </nav>
      <div class="user">
        <span v-if="user.realname">{{ user.realname }}</span>
        <a-button v-if="user.token" size="small" @click="onLogout">退出</a-button>
        <a-button v-else size="small" type="primary" @click="router.push('/login')">登录</a-button>
      </div>
    </header>
    <main class="main">
      <router-view />
    </main>
  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const user = useUserStore()

onMounted(() => {
  user.fetchProfile()
})

async function onLogout() {
  await user.logout()
  router.push('/login')
}
</script>

<style scoped>
.app-shell {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}
.topbar {
  display: flex;
  align-items: center;
  gap: 24px;
  height: 56px;
  padding: 0 24px;
  background: var(--app-panel);
  border-bottom: 1px solid var(--app-line);
}
.brand {
  font-weight: 700;
  letter-spacing: 0.02em;
  cursor: pointer;
}
.nav {
  display: flex;
  gap: 16px;
  flex: 1;
}
.nav a {
  text-decoration: none;
  color: var(--app-muted);
  font-weight: 500;
}
.nav a.router-link-active {
  color: var(--app-accent);
}
.user {
  display: flex;
  align-items: center;
  gap: 12px;
  color: var(--app-muted);
  font-size: 14px;
}
.main {
  flex: 1;
  padding: 24px;
}
</style>
