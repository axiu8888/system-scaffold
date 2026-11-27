<template>
  <div class="patient-page">
    <div class="page-head">
      <div>
        <h2>患者管理</h2>
        <p class="subtitle">按住院状态查看与管理患者信息</p>
      </div>
      <a-button type="primary" @click="onAdd">新增患者</a-button>
    </div>

    <a-card :bordered="false" class="table-card">
      <a-tabs v-model:activeKey="activeTab" @change="onTabChange">
        <a-tab-pane v-if="canSeeTab('inpatient')" key="inpatient" tab="住院患者">
          <template #tab>
            <span>住院患者 <a-badge :count="counts.inpatient" :number-style="badgeStyle" /></span>
          </template>
        </a-tab-pane>
        <a-tab-pane v-if="canSeeTab('outpatient')" key="outpatient" tab="出院患者">
          <template #tab>
            <span>出院患者 <a-badge :count="counts.outpatient" :number-style="badgeStyle" /></span>
          </template>
        </a-tab-pane>
        <a-tab-pane v-if="canSeeTab('clinic')" key="clinic" tab="门诊患者">
          <template #tab>
            <span>门诊患者 <a-badge :count="counts.clinic" :number-style="badgeStyle" /></span>
          </template>
        </a-tab-pane>
      </a-tabs>

      <div class="toolbar">
        <a-input
          v-model:value="keyword"
          allow-clear
          placeholder="搜索姓名 / 病历号 / 科室（输入即查询）"
          style="width: 260px"
        />
        <a-button @click="handleReset">重置</a-button>
        <span class="toolbar-tip">共 {{ pagination.total }} 条记录</span>
      </div>

      <a-table
        :columns="columns"
        :data-source="rows"
        :loading="loading"
        row-key="id"
        :pagination="pagination"
        size="middle"
        @change="onTableChange"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'gender'">
            <a-tag :color="record.gender === '男' ? 'blue' : 'pink'">{{ record.gender }}</a-tag>
          </template>
          <template v-if="column.key === 'status'">
            <a-tag :color="statusColor(record.status)">{{ record.status }}</a-tag>
          </template>
          <template v-if="column.key === 'action'">
            <a @click="onView(record)">查看</a>
            <a-divider type="vertical" />
            <a @click="onEdit(record)">编辑</a>
            <a-divider type="vertical" />
            <a-popconfirm title="确认删除该患者？" @confirm="onDelete(record)">
              <a class="danger">删除</a>
            </a-popconfirm>
          </template>
        </template>
      </a-table>
    </a-card>

    <a-modal
      v-model:open="formVisible"
      :title="form.id ? '编辑患者' : '新增患者'"
      width="640px"
      :confirm-loading="saving"
      @ok="onSave"
    >
      <a-form layout="horizontal" :model="form" :label-col="{ flex: '88px' }" :wrapper-col="{ flex: 'auto' }">
        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="姓名" required>
              <a-input v-model:value="form.name" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="性别" required>
              <a-select v-model:value="form.gender" :options="genderOptions" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="年龄" required>
              <a-input-number v-model:value="form.age" :min="0" :max="120" style="width: 100%" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="病历号">
              <a-input v-model:value="form.medicalNo" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="科室">
              <a-input v-model:value="form.dept" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="床位">
              <a-input v-model:value="form.bed" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="状态">
              <a-select v-model:value="form.status" :options="statusOptions" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="入院日期">
              <a-input v-model:value="form.admitDate" placeholder="YYYY-MM-DD" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="备注">
              <a-textarea v-model:value="form.remark" :rows="5" />
            </a-form-item>
          </a-col>
        </a-row>
      </a-form>
    </a-modal>

    <a-modal v-model:open="detailVisible" title="患者详情" width="560px" :footer="null">
      <a-descriptions :column="2" bordered v-if="detail.id">
        <a-descriptions-item label="姓名">{{ detail.name }}</a-descriptions-item>
        <a-descriptions-item label="性别">{{ detail.gender }}</a-descriptions-item>
        <a-descriptions-item label="年龄">{{ detail.age }}</a-descriptions-item>
        <a-descriptions-item label="病历号">{{ detail.medicalNo }}</a-descriptions-item>
        <a-descriptions-item label="科室">{{ detail.dept }}</a-descriptions-item>
        <a-descriptions-item label="床位">{{ detail.bed }}</a-descriptions-item>
        <a-descriptions-item label="状态">{{ detail.status }}</a-descriptions-item>
        <a-descriptions-item label="入院日期">{{ detail.admitDate }}</a-descriptions-item>
        <a-descriptions-item label="备注" :span="2">{{ detail.remark || '-' }}</a-descriptions-item>
      </a-descriptions>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { message } from 'ant-design-vue'
import type { TableColumnsType, TablePaginationConfig } from 'ant-design-vue'
import {
  createPatient,
  deletePatient,
  listPatients,
  updatePatient,
} from '@/api/patient'
import { useUserStore } from '@/stores/user'
import { useAutoQuery } from '@/utils/useAutoQuery'

interface Patient {
  id?: string
  patientType?: string
  name: string
  gender: '男' | '女'
  age: number
  medicalNo: string
  dept: string
  bed: string
  status: string
  admitDate: string
  remark: string
}

type TabKey = 'inpatient' | 'outpatient' | 'clinic'

/** 页面内 Tab 作为权限点：menu_type='tab' 的权限编码 */
const TAB_PERMS: Record<TabKey, string> = {
  inpatient: 'sys:patient:tab:inpatient',
  outpatient: 'sys:patient:tab:outpatient',
  clinic: 'sys:patient:tab:clinic',
}

const user = useUserStore()
const badgeStyle = { backgroundColor: '#0f766e' }

// 后端权限尚未加载时不隐藏任何 tab，避免首屏空白
function canSeeTab(key: TabKey) {
  if (!user.permissions.length) return true
  return user.hasAuth(TAB_PERMS[key])
}

const visibleTabs = computed<TabKey[]>(() =>
  (Object.keys(TAB_PERMS) as TabKey[]).filter(canSeeTab),
)

const activeTab = ref<TabKey>('inpatient')

watch(visibleTabs, (tabs) => {
  if (tabs.length && !tabs.includes(activeTab.value)) activeTab.value = tabs[0]
}, { immediate: true })
const keyword = ref('')
const loading = ref(false)
const rows = ref<Patient[]>([])
const counts = reactive<Record<TabKey, number>>({ inpatient: 0, outpatient: 0, clinic: 0 })

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showTotal: (t: number) => `共 ${t} 条`,
})

const columns: TableColumnsType = [
  { title: '姓名', dataIndex: 'name', key: 'name', width: 110 },
  { title: '性别', dataIndex: 'gender', key: 'gender', width: 80 },
  { title: '年龄', dataIndex: 'age', key: 'age', width: 70 },
  { title: '病历号', dataIndex: 'medicalNo', key: 'medicalNo', width: 150 },
  { title: '科室', dataIndex: 'dept', key: 'dept', width: 120 },
  { title: '床位', dataIndex: 'bed', key: 'bed', width: 90 },
  { title: '状态', dataIndex: 'status', key: 'status', width: 100 },
  { title: '入院日期', dataIndex: 'admitDate', key: 'admitDate', width: 120 },
  { title: '操作', key: 'action', width: 150 },
]

async function loadRows() {
  loading.value = true
  try {
    const { data } = await listPatients({
      pageNo: pagination.current,
      pageSize: pagination.pageSize,
      patientType: activeTab.value,
      keyword: keyword.value.trim() || undefined,
    })
    const result = (data.result ?? data.data) as
      | { records?: Patient[]; total?: number }
      | undefined
    rows.value = result?.records ?? []
    pagination.total = Number(result?.total || 0)
    counts[activeTab.value] = pagination.total
  } catch {
    rows.value = []
    pagination.total = 0
    counts[activeTab.value] = 0
  } finally {
    loading.value = false
  }
}

function onTableChange(pag: TablePaginationConfig) {
  pagination.current = pag.current || 1
  pagination.pageSize = pag.pageSize || 10
  loadRows()
}

function statusColor(status: string) {
  if (status === '住院中') return 'blue'
  if (status === '待手术' || status === '待接诊') return 'orange'
  if (status === '已出院' || status === '已接诊') return 'green'
  return 'default'
}

function handleSearch() {
  pagination.current = 1
  loadRows()
}

// 搜索条件双向绑定，输入后自动查询（防抖 300ms）；重置与 Tab 切换复用同一防抖触发器
const triggerSearch = useAutoQuery(keyword, handleSearch)

function onTabChange() {
  keyword.value = ''
  triggerSearch()
}

function handleReset() {
  keyword.value = ''
  triggerSearch()
}

const emptyForm = (): Patient => ({
  id: '', patientType: activeTab.value, name: '', gender: '男', age: 0,
  medicalNo: '', dept: '', bed: '',
  status: activeTab.value === 'outpatient' ? '已出院' : '住院中',
  admitDate: '', remark: '',
})
const form = reactive<Patient>(emptyForm())
const formVisible = ref(false)
const saving = ref(false)

const genderOptions = [
  { value: '男', label: '男' },
  { value: '女', label: '女' },
]
const statusOptions = ['住院中', '待手术', '已出院', '已接诊', '待接诊'].map((v) => ({ value: v, label: v }))

function resetForm() {
  Object.assign(form, emptyForm())
}

function onAdd() {
  resetForm()
  formVisible.value = true
}

function onEdit(row: Patient) {
  Object.assign(form, row)
  formVisible.value = true
}

async function onSave() {
  if (!form.name) {
    message.warning('请填写姓名')
    return
  }
  saving.value = true
  try {
    const payload: Record<string, unknown> = {
      ...form,
      patientType: form.patientType || activeTab.value,
    }
    if (form.id) {
      await updatePatient(payload)
      message.success('编辑成功')
    } else {
      await createPatient(payload)
      message.success('添加成功')
    }
    formVisible.value = false
    await loadRows()
  } finally {
    saving.value = false
  }
}

async function onDelete(row: Patient) {
  if (!row.id) return
  await deletePatient(row.id)
  message.success('删除成功')
  if (rows.value.length === 1 && pagination.current > 1) {
    pagination.current -= 1
  }
  await loadRows()
}

const detail = reactive<Patient>(emptyForm())
const detailVisible = ref(false)

function onView(row: Patient) {
  Object.assign(detail, row)
  detailVisible.value = true
}

onMounted(loadRows)
</script>

<style scoped>
.patient-page {
  max-width: 1240px;
  margin: 0 auto;
}
.page-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 16px;
}
.page-head h2 {
  margin: 0 0 4px;
  font-size: 22px;
}
.subtitle {
  margin: 0;
  color: var(--app-muted);
  font-size: 14px;
}
.table-card {
  border-radius: 14px;
}
.toolbar {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 8px 0 16px;
}
.toolbar-tip {
  margin-left: auto;
  color: var(--app-muted);
  font-size: 13px;
}
.danger {
  color: #dc2626;
}
</style>
