<template>
  <a-dropdown :trigger="['click']" placement="bottomRight">
    <a class="user-menu-trigger" @click.prevent>
      <a-avatar :size="28" class="user-menu-avatar">{{ avatarText }}</a-avatar>
      <span class="user-menu-name">{{ displayName }}</span>
      <DownOutlined class="user-menu-arrow" />
    </a>
    <template #overlay>
      <a-menu class="user-menu-dropdown" @click="onMenuClick">
        <a-menu-item key="profile">
          <UserOutlined class="menu-icon" />
          <span>账户信息</span>
        </a-menu-item>
        <a-menu-item key="password">
          <KeyOutlined class="menu-icon" />
          <span>修改密码</span>
        </a-menu-item>
        <a-menu-item key="theme">
          <BgColorsOutlined class="menu-icon" />
          <span>主题设置</span>
        </a-menu-item>
        <a-menu-divider />
        <a-menu-item key="logout">
          <LogoutOutlined class="menu-icon" />
          <span>退出登录</span>
        </a-menu-item>
        <a-menu-divider />
        <a-menu-item key="version">
          <InfoCircleOutlined class="menu-icon" />
          <span>版本 v{{ frontendVersion }}</span>
        </a-menu-item>
      </a-menu>
    </template>
  </a-dropdown>

  <!-- 账户信息 -->
  <a-modal
    v-model:open="profileVisible"
    title="账户信息"
    :footer="null"
    :width="520"
    destroy-on-close
  >
    <a-spin :spinning="profileLoading">
      <a-descriptions :column="2" bordered size="small">
        <a-descriptions-item label="用户名">{{ text(profile.username) }}</a-descriptions-item>
        <a-descriptions-item label="姓名">{{ text(profile.realname) }}</a-descriptions-item>
        <a-descriptions-item label="手机号">{{ text(profile.phone) }}</a-descriptions-item>
        <a-descriptions-item label="邮箱">{{ text(profile.email) }}</a-descriptions-item>
        <a-descriptions-item label="性别">{{ sexText }}</a-descriptions-item>
        <a-descriptions-item label="账号类型">{{ profile.superAdmin ? '超级管理员' : '普通用户' }}</a-descriptions-item>
        <a-descriptions-item label="所属机构" :span="2">{{ orgText }}</a-descriptions-item>
        <a-descriptions-item label="用户编号" :span="2">{{ text(profile.id) }}</a-descriptions-item>
      </a-descriptions>
    </a-spin>
  </a-modal>

  <!-- 修改密码 -->
  <a-modal
    v-model:open="passwordVisible"
    title="修改密码"
    :confirm-loading="saving"
    :width="440"
    destroy-on-close
    @ok="submitPassword"
    @cancel="closePassword"
  >
    <a-form
      ref="pwdFormRef"
      :model="pwdForm"
      :rules="pwdRules"
      layout="vertical"
      autocomplete="off"
      @submit.prevent="submitPassword"
    >
      <a-form-item label="原密码" name="oldPassword">
        <a-input
          v-model:value="pwdForm.oldPassword"
          type="password"
          placeholder="请输入原密码"
          autocomplete="current-password"
        />
      </a-form-item>
      <a-form-item label="新密码" name="newPassword">
        <a-input
          v-model:value="pwdForm.newPassword"
          type="password"
          placeholder="请输入新密码（6 至 32 位）"
          autocomplete="new-password"
        />
      </a-form-item>
      <a-form-item label="确认新密码" name="confirmPassword">
        <a-input
          v-model:value="pwdForm.confirmPassword"
          type="password"
          placeholder="请再次输入新密码"
          autocomplete="new-password"
        />
      </a-form-item>
    </a-form>
  </a-modal>

  <!-- 主题设置 -->
  <ThemeSettingsModal v-model:open="themeVisible" />
</template>

<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { message, type FormInstance } from 'ant-design-vue'
import {
  BgColorsOutlined,
  DownOutlined,
  InfoCircleOutlined,
  KeyOutlined,
  LogoutOutlined,
  UserOutlined,
} from '@ant-design/icons-vue'
import { useUserStore } from '@/stores/user'
import { getUserInfo } from '@/api/auth'
import request from '@/utils/request'
import ThemeSettingsModal from './ThemeSettingsModal.vue'

const emit = defineEmits<{ logout: [] }>()
const userStore = useUserStore()
const frontendVersion = __APP_VERSION__

const displayName = computed(() =>
  String(userStore.userInfo?.realname || userStore.userInfo?.username || '用户'),
)
const avatarText = computed(() => displayName.value.slice(0, 1) || '用')

function text(value: unknown): string {
  return value === null || value === undefined || value === '' ? '—' : String(value)
}

const profileVisible = ref(false)
const profileLoading = ref(false)
const profile = reactive<Record<string, unknown>>({})
const sexText = computed(() => {
  const sex = String(profile.sex ?? '')
  if (sex === '1') return '男'
  if (sex === '2') return '女'
  return '—'
})
const orgText = computed(() => {
  const list = profile.orgList
  if (!Array.isArray(list) || !list.length) return '—'
  return list
    .map((item) => {
      const org = item as Record<string, unknown>
      return String(org.orgName || org.name || '')
    })
    .filter(Boolean)
    .join('、') || '—'
})

async function openProfile() {
  profileVisible.value = true
  profileLoading.value = true
  try {
    const { data } = await getUserInfo()
    const info = (data.result ?? data.data) as Record<string, unknown> | undefined
    Object.assign(profile, info || userStore.userInfo || {})
  } catch {
    Object.assign(profile, userStore.userInfo || {})
  } finally {
    profileLoading.value = false
  }
}

const passwordVisible = ref(false)
const saving = ref(false)
const pwdFormRef = ref<FormInstance>()
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 32, message: '新密码长度需为 6 至 32 位', trigger: 'blur' },
    {
      validator: (_rule: unknown, value: string) =>
        !value || value !== pwdForm.oldPassword
          ? Promise.resolve()
          : Promise.reject(new Error('新密码不能与原密码相同')),
      trigger: 'blur',
    },
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (_rule: unknown, value: string) =>
        !value || value === pwdForm.newPassword
          ? Promise.resolve()
          : Promise.reject(new Error('两次输入的新密码不一致')),
      trigger: 'blur',
    },
  ],
}

function openPassword() {
  pwdForm.oldPassword = ''
  pwdForm.newPassword = ''
  pwdForm.confirmPassword = ''
  passwordVisible.value = true
}

function closePassword() {
  passwordVisible.value = false
}

async function submitPassword() {
  try {
    await pwdFormRef.value?.validate()
  } catch {
    return
  }
  saving.value = true
  try {
    await request.put('/sys/user/updatePassword', {
      oldPassword: pwdForm.oldPassword,
      password: pwdForm.newPassword,
    })
    message.success('密码修改成功')
    passwordVisible.value = false
  } catch (error) {
    message.error(error instanceof Error ? error.message : '密码修改失败')
  } finally {
    saving.value = false
  }
}

const themeVisible = ref(false)

async function handleLogout() {
  await userStore.logout()
  emit('logout')
}

function onMenuClick({ key }: { key: string | number }) {
  switch (String(key)) {
    case 'profile':
      void openProfile()
      break
    case 'password':
      openPassword()
      break
    case 'theme':
      themeVisible.value = true
      break
    case 'logout':
      void handleLogout()
      break
    case 'version':
      message.info(`当前版本 v${frontendVersion}`)
      break
  }
}
</script>

<style scoped>
.user-menu-trigger {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  color: var(--app-muted, #5b6b7c);
  font-size: 14px;
}

/* 与 antd 默认的 .anticon + span 间距叠加，保持图标与文字清晰分隔 */
.menu-icon {
  margin-right: 6px;
}

.user-menu-trigger:hover {
  color: var(--app-accent, #0f766e);
}

.user-menu-avatar {
  background: var(--app-accent, #0f766e);
  color: #fff;
  font-size: 13px;
}

.user-menu-name {
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.user-menu-arrow {
  font-size: 10px;
}
</style>
