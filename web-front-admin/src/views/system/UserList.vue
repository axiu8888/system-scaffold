<template>
  <div class="page">
    <div class="toolbar">
      <div class="toolbar-left">
        <a-form :model="query" layout="inline">
          <a-form-item>
            <a-input
              v-model:value="query.keyword"
              placeholder="用户名 / 姓名（输入即查询）"
              allow-clear
              autocomplete="off"
              style="width: 220px"
            />
          </a-form-item>
          <a-form-item>
            <a-space>
              <a-button @click="resetQuery">重置</a-button>
            </a-space>
          </a-form-item>
        </a-form>
      </div>
      <div class="toolbar-right">
        <a-button type="primary" @click="openModal()">新增用户</a-button>
      </div>
    </div>

    <a-table
      row-key="id"
      size="middle"
      :loading="loading"
      :columns="columns"
      :data-source="dataSource"
      :pagination="pagination"
      :scroll="{ y: scrollY }"
      @change="onTableChange"
    >
      <template #bodyCell="{ column, record, index }">
        <template v-if="column.key === 'action'">
          <a-space>
            <a @click="openModal(record)">编辑</a>
            <a @click="openPwd(record)">改密码</a>
            <a @click="toggleFreeze(record)">{{ Number(record.status) === 1 ? '冻结' : '解冻' }}</a>
            <a-popconfirm title="确认删除该用户？" @confirm="handleDelete(record.id)">
              <a class="danger">删除</a>
            </a-popconfirm>
          </a-space>
        </template>
        <a-popover
          v-else
          trigger="hover"
          placement="rightTop"
          :mouse-enter-delay="0.25"
          :mouse-leave-delay="0.1"
        >
          <template #content>
            <div class="user-preview">
              <div class="user-preview-head">
                <img v-if="record.avatar" :src="record.avatar" class="user-preview-avatar" alt="" />
                <div class="user-preview-title">
                  <div class="name">{{ record.realname || '-' }}</div>
                  <div class="sub">@{{ record.username }}</div>
                </div>
              </div>
              <dl class="user-preview-dl">
                <div><dt>用户类型</dt><dd>{{ dictLabel(userTypeOptions, record.userType) }}</dd></div>
                <div><dt>工号</dt><dd>{{ record.workNo || '-' }}</dd></div>
                <div><dt>岗位</dt><dd>{{ record.post || '-' }}</dd></div>
                <div><dt>性别</dt><dd>{{ dictLabel(sexOptions, record.sex) }}</dd></div>
                <div><dt>生日</dt><dd>{{ formatDate(record.birthday) }}</dd></div>
                <div><dt>手机号</dt><dd>{{ record.phone || '-' }}</dd></div>
                <div><dt>邮箱</dt><dd>{{ record.email || '-' }}</dd></div>
                <div><dt>状态</dt><dd>{{ dictLabel(statusOptions, record.status) }}</dd></div>
              </dl>
            </div>
          </template>
          <div class="cell-hover">
            <template v-if="column.key === 'index'">
              {{ (pagination.current - 1) * pagination.pageSize + index + 1 }}
            </template>
            <template v-else-if="column.key === 'userType'">
              {{ dictLabel(userTypeOptions, record.userType) }}
            </template>
            <template v-else-if="column.key === 'sex'">
              {{ dictLabel(sexOptions, record.sex) }}
            </template>
            <template v-else-if="column.key === 'status'">
              <a-tag :color="Number(record.status) === 1 ? 'green' : 'orange'">
                {{ dictLabel(statusOptions, record.status) || (Number(record.status) === 1 ? '正常' : '冻结') }}
              </a-tag>
            </template>
            <template v-else>
              {{ record[column.dataIndex as keyof UserRow] ?? '-' }}
            </template>
          </div>
        </a-popover>
      </template>
    </a-table>

    <a-modal
      v-model:open="visible"
      :title="form.id ? '编辑用户' : '新增用户'"
      :confirm-loading="saving"
      width="800px"
      destroy-on-close
      @ok="handleSave"
    >
      <!-- autocomplete="off"：关掉浏览器对本表单的资料自动填充（姓名/手机号/邮箱等） -->
      <a-form
        layout="horizontal"
        :model="form"
        class="modal-form"
        :label-col="{ flex: '80px' }"
        :wrapper-col="{ flex: 'auto' }"
        autocomplete="off"
      >
        <a-row :gutter="16">
          <a-col :span="24"><div class="modal-section">基本信息</div></a-col>
          <a-col :span="12">
            <!--
              id 不能取 "username"：a-form-item 的 name 会渲染成 input 的 DOM id，
              而 "username"/"password" 正好命中 Chrome 自动填充的启发式关键词，
              浏览器会把登录时保存的账号密码回填进这个「新建用户」弹窗。
              这里改用不命中关键词的 id，并显式声明 autocomplete="off"。
            -->
            <a-form-item label="用户名" name="username" html-for="acctField" required>
              <a-input
                v-model:value="form.username"
                :disabled="!!form.id"
                placeholder="登录账号"
                id="acctField"
                autocomplete="off"
              />
            </a-form-item>
          </a-col>
          <a-col v-if="!form.id" :span="12">
            <!-- 新建用户的密码按 Google 官方建议标记为 new-password，浏览器不会拿已保存的登录密码来填 -->
            <a-form-item label="密码" name="password" html-for="new-password" required>
              <a-input-password
                v-model:value="form.password"
                placeholder="登录密码"
                id="new-password"
                autocomplete="new-password"
              />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="姓名" name="realname" required>
              <a-input v-model:value="form.realname" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="工号" name="workNo">
              <a-input v-model:value="form.workNo" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="性别" name="sex">
              <a-radio-group v-model:value="form.sex">
                <a-radio v-for="opt in sexOptions" :key="opt.value" :value="opt.value">{{ opt.label }}</a-radio>
              </a-radio-group>
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="生日" name="birthday">
              <a-date-picker v-model:value="formBirthday" value-format="YYYY-MM-DD" style="width: 100%" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="手机号" name="phone">
              <a-input v-model:value="form.phone" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="邮箱" name="email">
              <a-input v-model:value="form.email" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="岗位" name="post">
              <a-input v-model:value="form.post" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="用户类型" name="userType">
              <a-select
                v-model:value="form.userType"
                allow-clear
                placeholder="请选择用户类型"
                :options="userTypeOptions"
              />
            </a-form-item>
          </a-col>
          <a-col :span="24"><div class="modal-section">账号归属</div></a-col>
          <a-col :span="24">
            <a-form-item label="头像 URL" name="avatar">
              <a-input v-model:value="form.avatar" placeholder="可选，头像地址" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="所属机构" name="orgIds">
              <a-tree-select
                v-model:value="formOrgIds"
                tree-checkable
                tree-check-strictly
                allow-clear
                tree-default-expand-all
                placeholder="选择机构（可单选或逐个勾选）"
                :tree-data="orgTree"
                :field-names="{ label: 'orgName', value: 'id', children: 'children' }"
              />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="角色" name="roleIds">
              <a-select
                v-model:value="formRoleIds"
                mode="multiple"
                allow-clear
                placeholder="选择角色"
                :options="roleOptions"
              />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="状态" name="status">
              <a-radio-group v-model:value="form.status">
                <a-radio v-for="opt in statusOptions" :key="opt.value" :value="opt.value">{{ opt.label }}</a-radio>
              </a-radio-group>
            </a-form-item>
          </a-col>
        </a-row>
      </a-form>
    </a-modal>

    <a-modal v-model:open="pwdVisible" title="修改密码" :confirm-loading="saving" width="480px" @ok="handlePwd">
      <a-form
        layout="horizontal"
        :model="pwdForm"
        class="modal-form"
        :label-col="{ flex: '80px' }"
        :wrapper-col="{ flex: 'auto' }"
        autocomplete="off"
      >
        <!-- 新密码同样是「设定新密码」语义，避免浏览器回填已保存的登录密码 -->
        <a-form-item label="新密码" name="newPassword" html-for="change-password" required>
          <a-input-password
            v-model:value="pwdForm.newPassword"
            id="change-password"
            autocomplete="new-password"
          />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useAutoQuery } from '@/utils/useAutoQuery'
import { useTableScrollY } from '@/utils/useTableScrollY'
import type { TableColumnsType, TablePaginationConfig } from 'ant-design-vue'
import { message } from 'ant-design-vue'
import request from '@/utils/request'
import { createUser, deleteUser, getUser, listUsers, updateUser } from '@/api/user'
import { listOrgTree } from '@/api/org'
import { listRoles } from '@/api/role'
import { fetchDictOptions, type DictOption } from '@/api/dict'

interface UserRow {
  id?: string
  username?: string
  realname?: string
  password?: string
  avatar?: string
  birthday?: string
  sex?: number
  email?: string
  phone?: string
  status?: number
  userType?: string
  workNo?: string
  post?: string
  userIdentity?: number
}

type OrgSelectValue = string | { value: string; label?: unknown }

const { scrollY } = useTableScrollY()
const loading = ref(false)
const saving = ref(false)
const visible = ref(false)
const pwdVisible = ref(false)
const dataSource = ref<UserRow[]>([])
const orgTree = ref<Record<string, unknown>[]>([])
const roleOptions = ref<{ label: string; value: string }[]>([])
const sexOptions = ref<DictOption[]>([])
const statusOptions = ref<DictOption[]>([])
const userTypeOptions = ref<DictOption[]>([])
/** 字典启用「默认项」时的默认值，新建表单用它预填 */
const sexDefault = ref<number | undefined>()
const statusDefault = ref<number | undefined>()
const userTypeDefault = ref<string | undefined>()
const formOrgIds = ref<OrgSelectValue[]>([])
const formRoleIds = ref<string[]>([])
const formBirthday = ref<string | undefined>()
const pwdUserId = ref('')
const pwdForm = reactive({ newPassword: '' })

const query = reactive({ keyword: '' })
const form = reactive<UserRow>({ status: 1 })
const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showTotal: (t: number) => `共 ${t} 条`,
})

const columns: TableColumnsType = [
  { title: '序号', key: 'index', width: 64, align: 'center' },
  { title: '用户名', dataIndex: 'username', key: 'username' },
  { title: '姓名', dataIndex: 'realname', key: 'realname' },
  { title: '用户类型', dataIndex: 'userType', key: 'userType', width: 100 },
  { title: '工号', dataIndex: 'workNo', key: 'workNo', width: 100 },
  { title: '性别', dataIndex: 'sex', key: 'sex', width: 72 },
  { title: '手机号', dataIndex: 'phone', key: 'phone', width: 130 },
  { title: '状态', dataIndex: 'status', key: 'status', width: 90 },
  { title: '操作', key: 'action', width: 220 },
]

function normalizeOrgIds(vals: OrgSelectValue[]): string[] {
  return vals
    .map((v) => (typeof v === 'string' ? v : String(v?.value ?? '')))
    .filter(Boolean)
}

function dictLabel(opts: DictOption[], value?: number | string) {
  if (value === undefined || value === null || value === '') return '-'
  const hit = opts.find((o) => String(o.value) === String(value))
  return hit?.label || String(value)
}

function formatDate(value?: string) {
  if (!value) return '-'
  return String(value).slice(0, 10)
}

function emptyForm(): UserRow {
  return {
    id: undefined,
    username: '',
    realname: '',
    password: '',
    avatar: '',
    birthday: undefined,
    // 字典开了「默认项」就用它预填，否则留空
    sex: sexDefault.value,
    email: '',
    phone: '',
    status: statusDefault.value ?? 1,
    userType: userTypeDefault.value ?? '',
    workNo: '',
    post: '',
    userIdentity: 1,
  }
}

const SEX_FALLBACK: DictOption[] = [
  { label: '男', value: 1 },
  { label: '女', value: 2 },
]
const STATUS_FALLBACK: DictOption[] = [
  { label: '正常', value: 1 },
  { label: '冻结', value: 2 },
]
const USER_TYPE_FALLBACK: DictOption[] = [
  { label: '医生', value: 'doctor' },
  { label: '治疗师', value: 'therapist' },
  { label: '护士', value: 'nurse' },
  { label: '管理员', value: 'admin' },
]

/** 拉取性别 / 状态 / 用户类型字典（打开表单前也会再拉一次） */
async function loadUserDicts() {
  const empty: { options: DictOption[]; defaultValue?: string | number } = { options: [] }
  const [sexRes, statusRes, userTypeRes] = await Promise.all([
    fetchDictOptions('sex').catch(() => empty),
    fetchDictOptions('user_status').catch(() => empty),
    fetchDictOptions('user_type', false).catch(() => empty),
  ])
  sexOptions.value = sexRes.options.length ? sexRes.options : SEX_FALLBACK
  statusOptions.value = statusRes.options.length ? statusRes.options : STATUS_FALLBACK
  userTypeOptions.value = userTypeRes.options.length ? userTypeRes.options : USER_TYPE_FALLBACK
  // 只有字典自己开了「默认项」才会带默认值过来
  sexDefault.value = sexRes.defaultValue as number | undefined
  statusDefault.value = statusRes.defaultValue as number | undefined
  userTypeDefault.value = userTypeRes.defaultValue as string | undefined
}

async function loadData() {
  loading.value = true
  try {
    const { data } = await listUsers({
      pageNo: pagination.current,
      pageSize: pagination.pageSize,
      keyword: query.keyword || undefined,
    })
    const result = (data.result ?? data.data) as { records?: UserRow[]; total?: number }
    dataSource.value = result?.records || []
    pagination.total = Number(result?.total || 0)
  } catch (e: unknown) {
    message.error((e as Error)?.message || '加载失败')
  } finally {
    loading.value = false
  }
}

async function loadMeta() {
  const [orgRes, roleRes] = await Promise.all([
    listOrgTree(),
    listRoles({ pageNo: 1, pageSize: 500 }),
    loadUserDicts(),
  ])
  orgTree.value = ((orgRes.data.result ?? orgRes.data.data) as Record<string, unknown>[]) || []
  const rolePage = (roleRes.data.result ?? roleRes.data.data) as { records?: Array<{ id: string; roleName: string }> }
  roleOptions.value = (rolePage?.records || []).map((r) => ({ label: r.roleName, value: r.id }))
}

function handleSearch() {
  pagination.current = 1
  loadData()
}
// 查询条件双向绑定，输入后自动查询（防抖 300ms）
const triggerSearch = useAutoQuery(query, handleSearch)
function resetQuery() {
  query.keyword = ''
  triggerSearch()
}
function onTableChange(pag: TablePaginationConfig) {
  pagination.current = pag.current || 1
  pagination.pageSize = pag.pageSize || 10
  loadData()
}

async function openModal(record?: UserRow) {
  // 打开弹窗时再拉一次字典，保证能看到 getDictItems/user_type 请求；
  // 必须先拉字典再初始化表单，才能用上字典的「默认项」
  await loadUserDicts()
  Object.assign(form, emptyForm())
  formOrgIds.value = []
  formRoleIds.value = []
  formBirthday.value = undefined
  if (record?.id) {
    const [detailRes, roleRes, orgRes] = await Promise.all([
      getUser(record.id),
      request.get('/sys/user/queryUserRole', { params: { userid: record.id } }),
      request.get('/sys/user/userOrgList', { params: { userId: record.id } }),
    ])
    const detail = ((detailRes.data.result ?? detailRes.data.data) as UserRow) || record
    Object.assign(form, {
      id: detail.id,
      username: detail.username,
      realname: detail.realname,
      avatar: detail.avatar || '',
      birthday: detail.birthday ? String(detail.birthday).slice(0, 10) : undefined,
      sex: detail.sex != null ? Number(detail.sex) : undefined,
      email: detail.email || '',
      phone: detail.phone || '',
      status: Number(detail.status) || 1,
      userType: detail.userType || '',
      workNo: detail.workNo || '',
      post: detail.post || '',
      userIdentity: detail.userIdentity != null ? Number(detail.userIdentity) : 1,
      password: undefined,
    })
    formBirthday.value = form.birthday
    formRoleIds.value = ((roleRes.data.result ?? roleRes.data.data) as string[]) || []
    const orgs = (orgRes.data.result ?? orgRes.data.data) as Array<{ id?: string; orgId?: string }>
    formOrgIds.value = (orgs || [])
      .map((o) => o.orgId || o.id || '')
      .filter(Boolean)
      .map((id) => ({ value: id }))
  }
  visible.value = true
}

async function handleSave() {
  if (!form.username?.trim() || !form.realname?.trim()) {
    message.warning('请填写用户名和姓名')
    return
  }
  if (!form.id && !form.password) {
    message.warning('请填写密码')
    return
  }
  saving.value = true
  try {
    const payload = {
      ...form,
      birthday: formBirthday.value || undefined,
      roleIds: formRoleIds.value.join(','),
      orgIds: normalizeOrgIds(formOrgIds.value).join(','),
    }
    if (form.id) await updateUser(payload)
    else await createUser(payload)
    message.success('保存成功')
    visible.value = false
    await loadData()
  } catch (e: unknown) {
    message.error((e as Error)?.message || '保存失败')
  } finally {
    saving.value = false
  }
}

async function handleDelete(id?: string) {
  if (!id) return
  await deleteUser(id)
  message.success('已删除')
  await loadData()
}

function openPwd(record: UserRow) {
  pwdUserId.value = record.id || ''
  pwdForm.newPassword = ''
  pwdVisible.value = true
}

async function handlePwd() {
  if (!pwdForm.newPassword) {
    message.warning('请输入新密码')
    return
  }
  saving.value = true
  try {
    await request.put('/sys/user/changePassword', { id: pwdUserId.value, password: pwdForm.newPassword })
    message.success('密码已修改')
    pwdVisible.value = false
  } catch (e: unknown) {
    message.error((e as Error)?.message || '修改失败')
  } finally {
    saving.value = false
  }
}

async function toggleFreeze(record: UserRow) {
  const status = Number(record.status) === 1 ? 2 : 1
  await request.put('/sys/user/frozenBatch', null, { params: { ids: record.id, status } })
  message.success('操作成功')
  await loadData()
}

onMounted(async () => {
  await loadMeta()
  await loadData()
})
</script>

<style scoped>
.toolbar {
  margin-bottom: 0;
}
.danger { color: #ff4d4f; }
.cell-hover {
  display: block;
  min-height: 22px;
  cursor: default;
}
.user-preview {
  min-width: 240px;
  max-width: 320px;
}
.user-preview-head {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
  padding-bottom: 8px;
  border-bottom: 1px solid #f0f0f0;
}
.user-preview-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
  background: #f5f5f5;
}
.user-preview-title .name {
  font-weight: 600;
  color: rgba(0, 0, 0, 0.88);
}
.user-preview-title .sub {
  font-size: 12px;
  color: rgba(0, 0, 0, 0.45);
}
.user-preview-dl {
  margin: 0;
  display: grid;
  gap: 6px;
}
.user-preview-dl > div {
  display: grid;
  grid-template-columns: 64px 1fr;
  gap: 8px;
  font-size: 13px;
  line-height: 1.4;
}
.user-preview-dl dt {
  margin: 0;
  color: rgba(0, 0, 0, 0.45);
}
.user-preview-dl dd {
  margin: 0;
  color: rgba(0, 0, 0, 0.88);
  word-break: break-all;
}
</style>
