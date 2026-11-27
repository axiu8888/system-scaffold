<template>
  <div class="login-page">
    <div class="panel">
      <h1>前后端管理系统</h1>
      <p class="sub">通用前端骨架 · 登录 / 路由 / 请求</p>
      <a-form layout="vertical" :model="form" @finish="handleLogin">
        <a-form-item label="用户名" name="username" required>
          <a-input v-model:value="form.username" placeholder="请输入用户名" />
        </a-form-item>
        <a-form-item label="密码" name="password" required>
          <a-input-password v-model:value="form.password" />
        </a-form-item>
        <a-button type="primary" html-type="submit" block :loading="loading">登录</a-button>
        <a-button block style="margin-top: 8px" @click="enterGuest">先逛逛（无登录）</a-button>
      </a-form>
      <p v-if="error" class="error">{{ error }}</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const user = useUserStore()
const loading = ref(false)
const error = ref('')
const form = reactive({ username: 'admin', password: 'Admin@123' })

async function handleLogin() {
  loading.value = true
  error.value = ''
  try {
    await user.login(form)
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/'
    router.replace(redirect || '/')
  } catch (e: unknown) {
    error.value = (e as Error)?.message || '登录失败（后端未启动时可点「先逛逛」）'
  } finally {
    loading.value = false
  }
}

function enterGuest() {
  router.replace('/')
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  place-items: center;
  padding: 24px;
  background:
    radial-gradient(ellipse 80% 60% at 20% 10%, #99f6e4 0%, transparent 55%),
    radial-gradient(ellipse 70% 50% at 90% 80%, #bfdbfe 0%, transparent 50%),
    var(--app-bg);
}
.panel {
  width: min(400px, 100%);
  padding: 32px 28px;
  background: var(--app-panel);
  border: 1px solid var(--app-line);
  border-radius: 16px;
  box-shadow: 0 18px 40px rgba(21, 32, 51, 0.08);
}
h1 {
  margin: 0 0 4px;
  font-size: 24px;
}
.sub {
  margin: 0 0 24px;
  color: var(--app-muted);
  font-size: 14px;
}
.error {
  margin: 12px 0 0;
  color: #b91c1c;
  font-size: 13px;
}
</style>
