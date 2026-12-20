<template>
  <div class="login-page">
    <div class="panel">
      <h1>{{ brand.name }}</h1>
      <p class="sub">{{ brand.tagline }}</p>
      <a-form class="login-form" layout="horizontal" :label-col="{ span: 6 }" :wrapper-col="{ span: 18 }" :model="form" @finish="handleLogin">
        <a-form-item label="用户名" name="username" required>
          <a-input v-model:value="form.username" placeholder="请输入用户名" />
        </a-form-item>
        <a-form-item label="密　码" name="password" required>
          <a-input-password v-model:value="form.password" />
        </a-form-item>
        <a-form-item label=" " :colon="false">
          <a-checkbox v-model:checked="remember">记住账号</a-checkbox>
        </a-form-item>
        <a-button type="primary" html-type="submit" block :loading="loading">登录</a-button>
      </a-form>
      <p v-if="error" class="error">{{ error }}</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { brand } from '@/config/brand'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const user = useUserStore()
const REMEMBER_KEY = 'web_login_remember'

// 记住的凭据做一次轻度编码，避免浏览器里明文展示密码（注意：这不是加密）
function encodeCredential(username: string, password: string): string {
  const bytes = new TextEncoder().encode(JSON.stringify({ username, password }))
  let binary = ''
  bytes.forEach((b) => (binary += String.fromCharCode(b)))
  return btoa(binary)
}

function decodeCredential(raw: string): { username: string; password: string } {
  try {
    const binary = atob(raw)
    const bytes = Uint8Array.from(binary, (c) => c.charCodeAt(0))
    const data = JSON.parse(new TextDecoder().decode(bytes)) as { username?: string; password?: string }
    return { username: data.username || '', password: data.password || '' }
  } catch {
    return { username: '', password: '' }
  }
}

const saved = decodeCredential(localStorage.getItem(REMEMBER_KEY) || '')
const loading = ref(false)
const error = ref('')
const remember = ref(Boolean(saved.username))
const form = reactive({ username: saved.username, password: saved.password })

async function handleLogin() {
  loading.value = true
  error.value = ''
  try {
    await user.login(form)
    if (remember.value) {
      localStorage.setItem(REMEMBER_KEY, encodeCredential(form.username, form.password))
    } else {
      localStorage.removeItem(REMEMBER_KEY)
    }
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/'
    router.replace(redirect || '/')
  } catch (e: unknown) {
    error.value = (e as Error)?.message || '登录失败，请检查账号密码或稍后重试'
  } finally {
    loading.value = false
  }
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

/* label 与输入框同一行：覆盖 Ant Design 窄屏(<=768px)把 horizontal 折叠成上下两行的响应式规则。
   注意真正的 flex 行容器是内层 .ant-form-item-row，且需禁止 wrap */
.login-form :deep(.ant-form-item) {
  margin-bottom: 14px;
}
.login-form :deep(.ant-form-item-row) {
  display: flex;
  flex-wrap: nowrap;
  align-items: center;
}
.login-form :deep(.ant-form-item-label) {
  flex: 0 0 76px !important;
  width: 76px !important;
  max-width: 76px !important;
  padding: 0;
  line-height: 32px;
}
.login-form :deep(.ant-form-item-label > label) {
  height: 32px;
}
.login-form :deep(.ant-form-item-control) {
  flex: 1 1 auto !important;
  min-width: 0;
  max-width: none !important;
}
/* “记住账号”行的占位 label 同样占 76px，让勾选框与上方输入框左对齐 */
</style>
