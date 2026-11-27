<template>
  <div class="login-page">
    <div class="login-card">
      <div class="brand">
        <span class="brand-dot" />
        <span class="brand-name">SCAFFOLD</span>
      </div>
      <h1 class="title">前后端管理系统</h1>
      <p class="subtitle">管理后台登录</p>

      <a-form :model="form" :rules="rules" layout="vertical" @finish="handleSubmit">
        <a-form-item label="用户名" name="username">
          <a-input
            v-model:value="form.username"
            size="large"
            placeholder="请输入用户名"
            allow-clear
          >
            <template #prefix>
              <UserOutlined />
            </template>
          </a-input>
        </a-form-item>
        <a-form-item label="密码" name="password">
          <a-input-password
            v-model:value="form.password"
            size="large"
            placeholder="请输入密码"
            allow-clear
          >
            <template #prefix>
              <LockOutlined />
            </template>
          </a-input-password>
        </a-form-item>
        <a-form-item>
          <a-button type="primary" html-type="submit" size="large" block :loading="loading">
            登录
          </a-button>
        </a-form-item>
      </a-form>
    </div>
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

const loading = ref(false)
const form = reactive({
  username: '',
  password: '',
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
  min-height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  background:
    linear-gradient(180deg, #f7f9fc 0%, #eef2f7 100%);
}

.login-card {
  width: 400px;
  padding: 36px 32px 28px;
  background: var(--app-surface);
  border: 1px solid var(--app-line);
  border-radius: 12px;
  box-shadow: 0 8px 24px rgba(28, 36, 40, 0.04);
}

.brand {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 20px;
}

.brand-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: var(--app-primary);
}

.brand-name {
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.12em;
  color: var(--app-muted);
}

.title {
  margin: 0;
  font-size: 22px;
  font-weight: 600;
  line-height: 1.35;
  color: var(--app-ink);
}

.subtitle {
  margin: 8px 0 28px;
  color: var(--app-muted);
  font-size: 14px;
}
</style>
