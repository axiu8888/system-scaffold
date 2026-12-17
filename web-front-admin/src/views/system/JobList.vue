<template>
  <div class="page">
    <div class="toolbar">
      <div class="toolbar-left">
        <a-form :model="query" layout="inline">
          <a-form-item>
            <a-input v-model:value="query.jobName" placeholder="任务名称（输入即查询）" allow-clear style="width: 180px" />
          </a-form-item>
          <a-form-item>
            <a-select v-model:value="query.status" placeholder="状态" allow-clear style="width: 120px">
              <a-select-option :value="0">正常</a-select-option>
              <a-select-option :value="-1">暂停</a-select-option>
            </a-select>
          </a-form-item>
          <a-form-item>
            <a-space>
              <a-button @click="resetQuery">重置</a-button>
            </a-space>
          </a-form-item>
        </a-form>
      </div>
      <div class="toolbar-right">
        <a-button type="primary" @click="openModal()">新增任务</a-button>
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
        <template v-if="column.key === 'index'">
          {{ (pagination.current - 1) * pagination.pageSize + index + 1 }}
        </template>
        <template v-else-if="column.key === 'status'">
          <a-tag :color="Number(record.status) === 0 ? 'green' : 'default'">
            {{ Number(record.status) === 0 ? '正常' : '暂停' }}
          </a-tag>
        </template>
        <template v-else-if="column.key === 'cronExpression'">
          <div>{{ record.cronExpression }}</div>
          <div class="cron-desc">{{ describeCron(record.cronExpression) }}</div>
        </template>
        <template v-else-if="column.key === 'concurrent'">
          {{ Number(record.concurrent) === 1 ? '允许' : '禁止' }}
        </template>
        <template v-else-if="column.key === 'action'">
          <a-space wrap>
            <a @click="openModal(record)">编辑</a>
            <a @click="handleRun(record.id)">执行一次</a>
            <a @click="toggleStatus(record)">
              {{ Number(record.status) === 0 ? '暂停' : '恢复' }}
            </a>
            <a @click="openLogs(record)">日志</a>
            <a-popconfirm title="确认删除该任务？" @confirm="handleDelete(record.id)">
              <a class="danger">删除</a>
            </a-popconfirm>
          </a-space>
        </template>
      </template>
    </a-table>

    <a-modal
      v-model:open="visible"
      :title="form.id ? '编辑任务' : '新增任务'"
      :confirm-loading="saving"
      width="820px"
      destroy-on-close
      @ok="handleSave"
    >
      <a-form layout="horizontal" :model="form" class="modal-form" :label-col="{ flex: '92px' }" :wrapper-col="{ flex: 'auto' }">
        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="任务名称" required>
              <a-input v-model:value="form.jobName" placeholder="如：示例心跳任务" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="Cron 表达式" required>
              <CronPicker v-model="form.cronExpression" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="调用目标" required>
              <a-input
                v-model:value="form.invokeTarget"
                placeholder="beanName.methodName"
              />
              <div class="field-hint">例：sampleQuartzTask.heartbeat（无参） / sampleQuartzTask.echo（配合下方参数）</div>
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="方法参数">
              <a-input
                v-model:value="form.parameter"
                placeholder="可选。不填则无参；填文本则作为 String；多参示例：'hi', true"
                allow-clear
              />
              <div class="field-hint">留空 = 不传参；普通文本传给 String 方法；多类型参数用表达式如 'a', true, 1</div>
            </a-form-item>
          </a-col>

          <a-col :span="8">
            <a-form-item label="状态">
              <a-radio-group v-model:value="form.status">
                <a-radio :value="0">正常</a-radio>
                <a-radio :value="-1">暂停</a-radio>
              </a-radio-group>
            </a-form-item>
          </a-col>
          <a-col :span="8">
            <a-form-item label="允许并发">
              <a-radio-group v-model:value="form.concurrent">
                <a-radio :value="1">是</a-radio>
                <a-radio :value="0">否</a-radio>
              </a-radio-group>
            </a-form-item>
          </a-col>
          <a-col :span="8">
            <a-form-item label="错过策略">
              <a-select v-model:value="form.misfirePolicy" style="width: 100%">
                <a-select-option :value="0">默认</a-select-option>
                <a-select-option :value="1">立即触发</a-select-option>
                <a-select-option :value="2">触发一次</a-select-option>
                <a-select-option :value="3">不触发</a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="描述">
              <a-textarea v-model:value="form.description" :rows="5" />
            </a-form-item>
          </a-col>
        </a-row>
      </a-form>
    </a-modal>

    <a-drawer v-model:open="logVisible" :title="`执行日志 - ${currentJobName}`" width="780" destroy-on-close>
      <div class="toolbar">
        <a-space>
          <a-button @click="loadLogs">刷新</a-button>
          <a-popconfirm title="清空该任务日志？" @confirm="handleClearLogs">
            <a-button danger>清空日志</a-button>
          </a-popconfirm>
        </a-space>
      </div>
      <a-table
        row-key="id"
        size="small"
        :loading="logLoading"
        :columns="logColumns"
        :data-source="logData"
        :pagination="logPagination"
        @change="onLogTableChange"
      >
          <template #bodyCell="{ column, record, index }">
            <template v-if="column.key === 'index'">
              {{ (logPagination.current - 1) * logPagination.pageSize + index + 1 }}
            </template>
            <template v-else-if="column.key === 'status'">
              <a-tag :color="Number(record.status) === 0 ? 'green' : 'red'">
                {{ Number(record.status) === 0 ? '成功' : '失败' }}
              </a-tag>
            </template>
            <template v-else-if="column.key === 'startTime' || column.key === 'endTime'">
              {{ formatDateTime(record[column.key] as string) }}
            </template>
          </template>
      </a-table>
    </a-drawer>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useAutoQuery } from '@/utils/useAutoQuery'
import { useTableScrollY } from '@/utils/useTableScrollY'
import type { TableColumnsType, TablePaginationConfig } from 'ant-design-vue'
import { message } from 'ant-design-vue'
import {
  changeJobStatus,
  clearJobLogs,
  createJob,
  deleteJob,
  listJobLogs,
  listJobs,
  runJob,
  updateJob,
} from '@/api/job'
import CronPicker from '@/components/CronPicker.vue'
import { describeCron } from '@/utils/cronDesc'
import { formatDateTime } from '@/utils/date'

interface JobRow {
  id?: string
  jobName?: string
  jobGroup?: string
  invokeTarget?: string
  cronExpression?: string
  misfirePolicy?: number
  concurrent?: number
  status?: number
  parameter?: string
  description?: string
}

const { scrollY } = useTableScrollY()
const loading = ref(false)
const saving = ref(false)
const visible = ref(false)
const dataSource = ref<JobRow[]>([])
const query = reactive<{ jobName: string; status?: number }>({ jobName: '' })
const form = reactive<JobRow>({})
const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showTotal: (t: number) => `共 ${t} 条`,
})

const logVisible = ref(false)
const logLoading = ref(false)
const logData = ref<Record<string, unknown>[]>([])
const currentJobId = ref('')
const currentJobName = ref('')
const logPagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showTotal: (t: number) => `共 ${t} 条`,
})

const columns: TableColumnsType = [
  { title: '序号', key: 'index', width: 64, align: 'center' },
  { title: '任务名称', dataIndex: 'jobName', key: 'jobName', width: 160 },
  { title: '调用目标', dataIndex: 'invokeTarget', key: 'invokeTarget', ellipsis: true, width: 180 },
  { title: '参数', dataIndex: 'parameter', key: 'parameter', ellipsis: true, width: 120 },
  { title: 'Cron', dataIndex: 'cronExpression', key: 'cronExpression', width: 220 },
  { title: '并发', key: 'concurrent', width: 80 },
  { title: '状态', key: 'status', width: 80 },
  { title: '操作', key: 'action', width: 280 },
]

const logColumns: TableColumnsType = [
  { title: '序号', key: 'index', width: 56, align: 'center' },
  { title: '状态', key: 'status', width: 80 },
  { title: '信息', dataIndex: 'jobMessage', key: 'jobMessage', ellipsis: true },
  { title: '开始时间', dataIndex: 'startTime', key: 'startTime', width: 180 },
  { title: '结束时间', dataIndex: 'endTime', key: 'endTime', width: 180 },
]

async function loadData() {
  loading.value = true
  try {
    const { data } = await listJobs({
      pageNo: pagination.current,
      pageSize: pagination.pageSize,
      jobName: query.jobName || undefined,
      status: query.status === undefined || query.status === null ? undefined : query.status,
    })
    const result = (data.result ?? data.data) as { records?: JobRow[]; total?: number }
    dataSource.value = result?.records || []
    pagination.total = Number(result?.total || 0)
  } catch (e: unknown) {
    message.error((e as Error)?.message || '加载失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pagination.current = 1
  loadData()
}
// 输入框、下拉框均双向绑定，任一变化后自动查询（防抖 300ms）
const triggerSearch = useAutoQuery(query, handleSearch)
function resetQuery() {
  query.jobName = ''
  query.status = undefined
  triggerSearch()
}
function onTableChange(pag: TablePaginationConfig) {
  pagination.current = pag.current || 1
  pagination.pageSize = pag.pageSize || 10
  loadData()
}

function openModal(record?: JobRow) {
  Object.assign(
    form,
    {
      id: undefined,
      jobName: '',
      invokeTarget: 'sampleQuartzTask.heartbeat',
      cronExpression: '0 0/10 * * * ?',
      misfirePolicy: 0,
      concurrent: 1,
      status: -1,
      parameter: '',
      description: '',
    },
    record || {},
  )
  visible.value = true
}

async function handleSave() {
  if (!form.jobName?.trim() || !form.invokeTarget?.trim() || !form.cronExpression?.trim()) {
    message.warning('请填写任务名称、调用目标和 Cron')
    return
  }
  saving.value = true
  try {
    const payload = { ...form, jobGroup: 'DEFAULT' }
    if (form.id) await updateJob(payload)
    else await createJob(payload)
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
  await deleteJob(id)
  message.success('已删除')
  await loadData()
}

async function toggleStatus(record: JobRow) {
  if (!record.id) return
  const next = Number(record.status) === 0 ? -1 : 0
  await changeJobStatus(record.id, next)
  message.success(next === 0 ? '已恢复' : '已暂停')
  await loadData()
}

async function handleRun(id?: string) {
  if (!id) return
  await runJob(id)
  message.success('已触发执行')
}

async function openLogs(record: JobRow) {
  currentJobId.value = record.id || ''
  currentJobName.value = record.jobName || ''
  logPagination.current = 1
  logVisible.value = true
  await loadLogs()
}

async function loadLogs() {
  if (!currentJobId.value) return
  logLoading.value = true
  try {
    const { data } = await listJobLogs({
      pageNo: logPagination.current,
      pageSize: logPagination.pageSize,
      jobId: currentJobId.value,
    })
    const result = (data.result ?? data.data) as { records?: Record<string, unknown>[]; total?: number }
    logData.value = result?.records || []
    logPagination.total = Number(result?.total || 0)
  } finally {
    logLoading.value = false
  }
}

function onLogTableChange(pag: TablePaginationConfig) {
  logPagination.current = pag.current || 1
  logPagination.pageSize = pag.pageSize || 10
  loadLogs()
}

async function handleClearLogs() {
  await clearJobLogs(currentJobId.value)
  message.success('已清空')
  await loadLogs()
}

onMounted(loadData)
</script>

<style scoped>
.toolbar {
  margin-bottom: 12px;
  display: flex;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
}
.danger {
  color: #ff4d4f;
}
.cron-desc {
  margin-top: 2px;
  color: rgba(0, 0, 0, 0.45);
  font-size: 12px;
  line-height: 1.4;
  white-space: normal;
}
</style>
