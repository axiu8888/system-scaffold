<template>
  <div class="login-page">
    <div class="backdrop" aria-hidden="true" />
    <section class="card">
      <aside class="brand">
        <div class="logo" aria-hidden="true">
          <i /><i />
        </div>
        <div class="brand-name">系统管理</div>
      </aside>

      <main class="form-side">
        <div class="form-wrap">
          <h1>登录</h1>

          <a-form
            :model="form"
            :rules="rules"
            layout="horizontal"
            hide-required-mark
            :label-col="{ flex: '56px' }"
            :wrapper-col="{ flex: '1' }"
            @finish="handleSubmit"
          >
            <a-form-item label="用户名" name="username">
              <a-input
                v-model:value="form.username"
                size="large"
                placeholder="请输入用户名"
                autocomplete="username"
                allow-clear
              >
                <template #prefix>
                  <UserOutlined />
                </template>
              </a-input>
            </a-form-item>
            <a-form-item label="密　码" name="password">
              <a-input-password
                v-model:value="form.password"
                size="large"
                placeholder="请输入密码"
                autocomplete="current-password"
              >
                <template #prefix>
                  <LockOutlined />
                </template>
              </a-input-password>
            </a-form-item>
            <a-form-item class="remember-row" :colon="false" label=" ">
              <a-checkbox v-model:checked="remember">记住账号</a-checkbox>
            </a-form-item>
            <a-form-item class="submit-row" :colon="false" label=" ">
              <a-button type="primary" html-type="submit" size="large" block :loading="loading">
                登录
              </a-button>
            </a-form-item>
          </a-form>
        </div>
      </main>
    </section>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import type { Rule } from 'ant-design-vue/es/form'
import { UserOutlined, LockOutlined } from '@ant-design/icons-vue'
import { useUserStore } from '@/stores/user'
import { usePermissionStore } from '@/stores/permission'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const permissionStore = usePermissionStore()

const REMEMBER_KEY = 'admin_login_remember'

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

// 兼容旧版只记住用户名的 key
const legacyUsername = localStorage.getItem('admin_login_remember_username') || ''
const saved = decodeCredential(localStorage.getItem(REMEMBER_KEY) || '')
if (!saved.username && legacyUsername) saved.username = legacyUsername

const loading = ref(false)
const remember = ref(Boolean(saved.username))
const form = reactive({
  username: saved.username,
  password: saved.password,
})

const rules: Record<string, Rule[]> = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

async function handleSubmit() {
  loading.value = true
  try {
    await userStore.login({
      username: form.username,
      password: form.password,
    })
    if (remember.value) {
      localStorage.setItem(REMEMBER_KEY, encodeCredential(form.username, form.password))
    } else {
      localStorage.removeItem(REMEMBER_KEY)
      // 旧版 key 一并清掉，避免下次登录又被回填
      localStorage.removeItem('admin_login_remember_username')
    }
    permissionStore.reset()
    message.success('登录成功')
    const redirect = (route.query.redirect as string) || '/'
    router.replace(redirect)
  } catch (error: unknown) {
    const err = error as { response?: { data?: { message?: string; msg?: string } }; message?: string }
    message.error(err?.response?.data?.message || err?.response?.data?.msg || err?.message || '登录失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  position: relative;
  min-height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 32px 20px;
  overflow: hidden;
  background:
    radial-gradient(720px 420px at 8% 0%, rgba(37, 99, 235, 0.42), transparent 62%),
    radial-gradient(640px 380px at 100% 100%, rgba(37, 99, 235, 0.22), transparent 58%),
    #0b1220;
}

.backdrop {
  position: absolute;
  inset: 0;
  pointer-events: none;
  background-image:
    linear-gradient(rgba(255, 255, 255, 0.045) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.045) 1px, transparent 1px);
  background-size: 56px 56px;
  mask-image: radial-gradient(ellipse at center, #000 20%, transparent 72%);
}

.card {
  position: relative;
  width: min(880px, 100%);
  min-height: 500px;
  display: grid;
  grid-template-columns: 300px 1fr;
  background: #fff;
  border-radius: 20px;
  overflow: hidden;
  box-shadow:
    0 1px 0 rgba(255, 255, 255, 0.08) inset,
    0 24px 64px rgba(2, 6, 23, 0.45);
}

.brand {
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 20px;
  padding: 48px 40px;
  color: #fff;
  background:
    radial-gradient(280px 180px at 0% 0%, rgba(59, 130, 246, 0.45), transparent 70%),
    #111827;
}

.logo {
  position: relative;
  width: 48px;
  height: 48px;
}

.logo i {
  position: absolute;
  display: block;
  width: 30px;
  height: 30px;
  border-radius: 8px;
}

.logo i:first-child {
  right: 0;
  bottom: 0;
  background: rgba(255, 255, 255, 0.22);
}

.logo i:last-child {
  left: 0;
  top: 0;
  background: var(--app-primary, #2563eb);
  box-shadow: 0 8px 18px rgba(0, 0, 0, 0.18);
}

.brand-name {
  font-size: 28px;
  font-weight: 600;
  letter-spacing: 0.06em;
  line-height: 1.25;
}

.form-side {
  display: flex;
  align-items: center;
  padding: 48px 52px;
  background: #fff;
}

.form-wrap {
  width: 100%;
}

h1 {
  margin: 0 0 28px;
  font-size: 26px;
  font-weight: 600;
  line-height: 1.3;
  color: var(--app-ink-strong);
}

.remember-row,
.submit-row {
  margin-bottom: 0;
}

.remember-row {
  margin-top: -4px;
  margin-bottom: 18px;
}

.remember-row :deep(.ant-form-item-label),
.submit-row :deep(.ant-form-item-label) {
  visibility: hidden;
}

.form-wrap :deep(.ant-form-item) {
  margin-bottom: 18px;
}

.form-wrap :deep(.ant-form-item-row) {
  flex-wrap: nowrap;
  align-items: flex-start;
}

.form-wrap :deep(.ant-form-item-label) {
  display: flex;
  justify-content: flex-end;
  padding: 0 14px 0 0;
  line-height: 44px;
}

.form-wrap :deep(.ant-form-item-label > label) {
  height: 44px;
  color: var(--app-ink-strong);
  font-weight: 500;
}

.form-wrap :deep(.ant-form-item-label > label::after) {
  margin-inline-end: 0;
}

.form-wrap :deep(.ant-form-item-explain) {
  min-height: 0;
  font-size: 12px;
}

.form-wrap :deep(.ant-input-affix-wrapper),
.form-wrap :deep(.ant-input-affix-wrapper-lg) {
  height: 44px;
  padding-inline: 12px;
  border-radius: 10px;
  border-color: #e2e8f0;
  background: #f8fafc;
}

.form-wrap :deep(.ant-input-affix-wrapper .ant-input) {
  background: transparent;
}

.form-wrap :deep(.ant-input-affix-wrapper:hover),
.form-wrap :deep(.ant-input-affix-wrapper-focused) {
  background: #fff;
  border-color: var(--app-primary);
}

.form-wrap :deep(.ant-input-prefix) {
  margin-inline-end: 8px;
  color: #94a3b8;
}

.form-wrap :deep(.ant-checkbox-wrapper) {
  color: var(--app-ink);
}

.form-wrap :deep(.ant-btn-lg) {
  height: 44px;
  border-radius: 10px;
  font-size: 15px;
  font-weight: 500;
  box-shadow: 0 8px 18px rgba(37, 99, 235, 0.28);
}

@media (max-width: 760px) {
  .login-page {
    align-items: flex-start;
    padding: 20px 16px;
  }

  .card {
    grid-template-columns: 1fr;
    min-height: 0;
  }

  .brand {
    flex-direction: row;
    align-items: center;
    justify-content: flex-start;
    gap: 16px;
    padding: 22px 22px 20px;
  }

  .brand-name {
    font-size: 20px;
  }

  .form-side {
    padding: 28px 22px 32px;
  }
}
</style>
