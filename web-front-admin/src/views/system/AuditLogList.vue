<template>
  <div class="page">
    <div class="toolbar">
      <div class="toolbar-left">
        <a-radio-group
          v-model:value="query.logType"
          button-style="solid"
          class="type-switch"
          @change="onTypeChange"
        >
          <a-radio-button value="">全部</a-radio-button>
          <a-radio-button value="oper">操作日志</a-radio-button>
          <a-radio-button value="login">登录日志</a-radio-button>
        </a-radio-group>
        <a-form :model="query" layout="inline">
          <a-form-item>
            <a-input
              v-model:value="query.keyword"
              :placeholder="keywordPlaceholder"
              allow-clear
              style="width: 220px"
            />
          </a-form-item>
          <a-form-item>
            <a-select v-model:value="query.businessType" placeholder="业务类型" allow-clear style="width: 120px">
              <a-select-option v-for="item in businessTypes" :key="item.value" :value="item.value">
                {{ item.label }}
              </a-select-option>
            </a-select>
          </a-form-item>
          <a-form-item>
            <a-select v-model:value="query.status" placeholder="状态" allow-clear style="width: 100px">
              <a-select-option :value="0">成功</a-select-option>
              <a-select-option :value="1">失败</a-select-option>
            </a-select>
          </a-form-item>
          <a-form-item>
            <a-range-picker
              v-model:value="query.range"
              show-time
              value-format="YYYY-MM-DD HH:mm:ss"
              :placeholder="['开始时间', '结束时间']"
              style="width: 350px"
            />
          </a-form-item>
          <a-form-item>
            <a-button @click="resetQuery">重置</a-button>
          </a-form-item>
        </a-form>
      </div>
      <div class="toolbar-right">
        <a-space>
          <a-popconfirm
            title="确认删除选中的日志？"
            :disabled="!selectedRowKeys.length"
            @confirm="handleRemove"
          >
            <a-button danger :disabled="!selectedRowKeys.length">删除选中</a-button>
          </a-popconfirm>
          <a-popconfirm :title="cleanTip" @confirm="handleClean">
            <a-button danger>清空</a-button>
          </a-popconfirm>
        </a-space>
      </div>
    </div>

    <a-table
      row-key="id"
      size="middle"
      :loading="loading"
      :columns="columns"
      :data-source="dataSource"
      :row-selection="{ selectedRowKeys, onChange: onSelectChange }"
      :pagination="pagination"
      :scroll="{ x: 1340, y: scrollY }"
      @change="onTableChange"
    >
      <template #bodyCell="{ column, record, index }">
        <template v-if="column.key === 'index'">
          {{ (pagination.current - 1) * pagination.pageSize + index + 1 }}
        </template>
        <template v-else-if="column.key === 'createTime'">
          {{ formatDateTime(record.createTime) }}
        </template>
        <template v-else-if="column.key === 'logType'">
          <a-tag :color="record.logType === 'login' ? 'cyan' : 'blue'">
            {{ record.logType === 'login' ? '登录' : '操作' }}
          </a-tag>
        </template>
        <template v-else-if="column.key === 'title'">
          <div class="main-cell">{{ record.title || '-' }}</div>
          <div class="sub-cell">
            <a-tag :color="typeColor(record.businessType)">{{ typeLabel(record.businessType) }}</a-tag>
          </div>
        </template>
        <template v-else-if="column.key === 'account'">
          <div>{{ record.realName || record.username || '-' }}</div>
          <div v-if="record.realName && record.username" class="sub-cell">{{ record.username }}</div>
        </template>
        <template v-else-if="column.key === 'source'">
          <template v-if="record.logType === 'login'">
            <span>{{ record.browser || '-' }}</span>
            <span class="sub-cell"> · {{ record.os || '-' }}</span>
          </template>
          <template v-else>
            <span class="method-tag">{{ record.requestMethod }}</span>
            <span class="mono-cell">{{ record.requestUrl }}</span>
          </template>
        </template>
        <template v-else-if="column.key === 'ip'">
          <div>{{ record.ip || '-' }}</div>
          <div v-if="record.location" class="sub-cell">{{ record.location }}</div>
        </template>
        <template v-else-if="column.key === 'costTime'">
          {{ record.costTime == null ? '-' : `${record.costTime} ms` }}
        </template>
        <template v-else-if="column.key === 'status'">
          <a-tag :color="Number(record.status) === 0 ? 'green' : 'red'">
            {{ Number(record.status) === 0 ? '成功' : '失败' }}
          </a-tag>
        </template>
        <template v-else-if="column.key === 'action'">
          <a @click="openDetail(record)">详情</a>
        </template>
      </template>
    </a-table>

    <a-drawer v-model:open="detailVisible" title="审计日志详情" width="760" destroy-on-close>
      <template v-if="detail">
        <a-descriptions size="small" bordered :column="2" class="detail-meta">
          <a-descriptions-item label="类型">
            <a-tag :color="detail.logType === 'login' ? 'cyan' : 'blue'">
              {{ detail.logType === 'login' ? '登录日志' : '操作日志' }}
            </a-tag>
          </a-descriptions-item>
          <a-descriptions-item label="状态">
            <a-tag :color="Number(detail.status) === 0 ? 'green' : 'red'">
              {{ Number(detail.status) === 0 ? '成功' : '失败' }}
            </a-tag>
          </a-descriptions-item>
          <a-descriptions-item label="标题" :span="2">{{ detail.title || '-' }}</a-descriptions-item>
          <a-descriptions-item label="业务类型">
            <a-tag :color="typeColor(detail.businessType)">{{ typeLabel(detail.businessType) }}</a-tag>
          </a-descriptions-item>
          <a-descriptions-item label="耗时">
            {{ detail.costTime == null ? '-' : `${detail.costTime} ms` }}
          </a-descriptions-item>
          <a-descriptions-item label="账号">{{ detail.username || '-' }}</a-descriptions-item>
          <a-descriptions-item label="姓名">{{ detail.realName || '-' }}</a-descriptions-item>
          <a-descriptions-item label="IP">
            {{ detail.ip || '-' }}{{ detail.location ? `（${detail.location}）` : '' }}
          </a-descriptions-item>
          <a-descriptions-item label="客户端">
            {{ [detail.browser, detail.os].filter(Boolean).join(' · ') || '-' }}
          </a-descriptions-item>
          <a-descriptions-item label="请求方式">{{ detail.requestMethod || '-' }}</a-descriptions-item>
          <a-descriptions-item label="机构">{{ detail.orgId || '-' }}</a-descriptions-item>
          <a-descriptions-item label="请求地址" :span="2">
            <a-typography-text :copyable="{ text: String(detail.requestUrl || '') }">
              {{ detail.requestUrl || '-' }}
            </a-typography-text>
          </a-descriptions-item>
          <a-descriptions-item v-if="detail.method" label="执行方法" :span="2">
            {{ detail.method }}
          </a-descriptions-item>
          <a-descriptions-item label="traceId" :span="2">
            <a-typography-text v-if="detail.traceId" :copyable="{ text: detail.traceId }">
              {{ detail.traceId }}
            </a-typography-text>
            <span v-else>-</span>
          </a-descriptions-item>
          <a-descriptions-item label="记录时间" :span="2">
            {{ formatDateTime(detail.createTime) }}
          </a-descriptions-item>
        </a-descriptions>

        <div v-if="detail.requestParam" class="detail-block">
          <div class="block-title">请求参数</div>
          <pre class="code-block">{{ pretty(detail.requestParam) }}</pre>
        </div>
        <div v-if="detail.responseBody" class="detail-block">
          <div class="block-title">响应结果</div>
          <pre class="code-block">{{ pretty(detail.responseBody) }}</pre>
        </div>
        <div v-if="detail.errorMsg" class="detail-block">
          <div class="block-title">异常信息</div>
          <pre class="code-block error-block">{{ detail.errorMsg }}</pre>
        </div>
        <div v-if="detail.msg" class="detail-block">
          <div class="block-title">提示信息</div>
          <pre class="code-block">{{ detail.msg }}</pre>
        </div>
      </template>
      <a-spin v-else />
    </a-drawer>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import type { TableColumnsType, TablePaginationConfig } from 'ant-design-vue'
import { message } from 'ant-design-vue'
import { useAutoQuery } from '@/utils/useAutoQuery'
import { useTableScrollY } from '@/utils/useTableScrollY'
import { cleanAuditLogs, getAuditLog, listAuditLogs, removeAuditLogs, type AuditLogRow } from '@/api/log'
import { formatDateTime } from '@/utils/date'

const businessTypeList = [
  { value: 'INSERT', label: '新增', color: 'green', scope: 'oper' },
  { value: 'UPDATE', label: '修改', color: 'blue', scope: 'oper' },
  { value: 'DELETE', label: '删除', color: 'red', scope: 'oper' },
  { value: 'GRANT', label: '授权', color: 'purple', scope: 'oper' },
  { value: 'EXPORT', label: '导出', color: 'orange', scope: 'oper' },
  { value: 'IMPORT', label: '导入', color: 'cyan', scope: 'oper' },
  { value: 'CLEAN', label: '清空', color: 'volcano', scope: 'oper' },
  { value: 'OTHER', label: '其它', color: 'default', scope: 'oper' },
  { value: 'LOGIN', label: '登录', color: 'blue', scope: 'login' },
  { value: 'LOGOUT', label: '登出', color: 'default', scope: 'login' },
]

const { scrollY } = useTableScrollY()
const loading = ref(false)
const dataSource = ref<AuditLogRow[]>([])
const selectedRowKeys = ref<(string | number)[]>([])
const detailVisible = ref(false)
const detail = ref<AuditLogRow | null>(null)

const query = reactive<{
  logType: string
  keyword: string
  businessType?: string
  status?: number
  range?: any
}>({ logType: '', keyword: '' })

const businessTypes = computed(() => {
  if (!query.logType) {
    return businessTypeList
  }
  return businessTypeList.filter((item) => item.scope === query.logType)
})

const keywordPlaceholder = computed(() => {
  if (query.logType === 'login') {
    return '账号 / 姓名（输入即查询）'
  }
  if (query.logType === 'oper') {
    return '标题 / 操作人 / 地址（输入即查询）'
  }
  return '标题 / 账号 / 姓名 / 地址（输入即查询）'
})

const cleanTip = computed(() => {
  const label = query.logType === 'oper' ? '操作日志' : query.logType === 'login' ? '登录日志' : '全部审计日志'
  return `确认清空${label}？该操作不可恢复。`
})

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showTotal: (t: number) => `共 ${t} 条`,
})

const columns: TableColumnsType = [
  { title: '序号', key: 'index', width: 64, align: 'center' },
  { title: '时间', dataIndex: 'createTime', key: 'createTime', width: 170 },
  { title: '类型', key: 'logType', width: 90 },
  { title: '动作', key: 'title', width: 200, ellipsis: true },
  { title: '账号', key: 'account', width: 140 },
  { title: '来源', key: 'source', width: 260, ellipsis: true },
  { title: 'IP', key: 'ip', width: 140 },
  { title: '状态', key: 'status', width: 80 },
  { title: '耗时', key: 'costTime', width: 90, align: 'right' },
  { title: '操作', key: 'action', width: 70, fixed: 'right' },
]

function typeLabel(value?: string) {
  return businessTypeList.find((item) => item.value === value)?.label || value || '其它'
}

function typeColor(value?: string) {
  return businessTypeList.find((item) => item.value === value)?.color || 'default'
}

function pretty(text?: string) {
  if (!text) {
    return '-'
  }
  try {
    return JSON.stringify(JSON.parse(text), null, 2)
  } catch {
    return text
  }
}

async function loadData() {
  loading.value = true
  try {
    const { data } = await listAuditLogs({
      pageNo: pagination.current,
      pageSize: pagination.pageSize,
      logType: query.logType || undefined,
      keyword: query.keyword || undefined,
      businessType: query.businessType || undefined,
      status: query.status,
      beginTime: query.range?.[0],
      endTime: query.range?.[1],
    })
    const result = (data.result ?? data.data) as { records?: AuditLogRow[]; total?: number }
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

const triggerSearch = useAutoQuery(query, handleSearch)

function onTypeChange() {
  query.businessType = undefined
  selectedRowKeys.value = []
}

function resetQuery() {
  query.logType = ''
  query.keyword = ''
  query.businessType = undefined
  query.status = undefined
  query.range = undefined
  pagination.current = 1
  triggerSearch()
}

function onTableChange(pag: TablePaginationConfig) {
  pagination.current = pag.current || 1
  pagination.pageSize = pag.pageSize || 10
  loadData()
}

function onSelectChange(keys: (string | number)[]) {
  selectedRowKeys.value = keys
}

async function handleRemove() {
  try {
    await removeAuditLogs(selectedRowKeys.value.map((key) => String(key)))
    message.success('删除成功')
    selectedRowKeys.value = []
    loadData()
  } catch (e: unknown) {
    message.error((e as Error)?.message || '删除失败')
  }
}

async function handleClean() {
  try {
    await cleanAuditLogs(query.logType || undefined)
    message.success('已清空')
    pagination.current = 1
    selectedRowKeys.value = []
    loadData()
  } catch (e: unknown) {
    message.error((e as Error)?.message || '清空失败')
  }
}

async function openDetail(row: AuditLogRow) {
  detail.value = row
  detailVisible.value = true
  if (!row.id) {
    return
  }
  try {
    const { data } = await getAuditLog(row.id)
    const result = (data.result ?? data.data) as AuditLogRow
    if (result) {
      detail.value = result
    }
  } catch (e: unknown) {
    message.error((e as Error)?.message || '加载详情失败')
  }
}

onMounted(loadData)
</script>

<style scoped>
.type-switch {
  margin-right: 8px;
}

.main-cell {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.method-tag {
  display: inline-block;
  min-width: 52px;
  margin-right: 8px;
  padding: 0 6px;
  border-radius: 4px;
  background: rgba(0, 0, 0, 0.04);
  font-family: var(--font-mono, monospace);
  font-size: 12px;
  text-align: center;
}

.mono-cell {
  font-family: var(--font-mono, monospace);
  font-size: 12px;
}

.sub-cell {
  color: rgba(0, 0, 0, 0.45);
  font-size: 12px;
}

.detail-meta {
  margin-bottom: 16px;
}

.detail-block {
  margin-bottom: 16px;
}

.block-title {
  margin-bottom: 8px;
  font-weight: 500;
}

.code-block {
  max-height: 280px;
  margin: 0;
  padding: 12px;
  overflow: auto;
  border: 1px solid #f0f0f0;
  border-radius: 8px;
  background: #fafafa;
  font-family: var(--font-mono, monospace);
  font-size: 12px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-all;
}

.error-block {
  border-color: #ffccc7;
  background: #fff2f0;
}
</style>
