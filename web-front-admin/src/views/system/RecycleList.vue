<template>
  <div class="page">
    <a-tabs v-model:activeKey="activeTab" @change="onTabChange">
      <a-tab-pane key="bin" tab="回收站">
        <div class="toolbar">
          <a-space>
            <a-input v-model:value="tableName" placeholder="表名，如 sys_user" allow-clear style="width: 200px" />
            <a-button @click="resetTableName">重置</a-button>
            <a-button :disabled="!selectedRowKeys.length" @click="restoreSelected">还原选中</a-button>
          </a-space>
        </div>
        <a-table
          row-key="id"
          size="middle"
          :loading="loading"
          :columns="binColumns"
          :data-source="binData"
          :row-selection="{ selectedRowKeys, onChange: onSelectChange }"
          :pagination="pagination"
          :scroll="{ y: scrollY }"
          @change="onTableChange"
        >
          <template #bodyCell="{ column, record, index }">
            <template v-if="column.key === 'index'">
              {{ (pagination.current - 1) * pagination.pageSize + index + 1 }}
            </template>
            <template v-else-if="column.key === 'recordId'">
              <a-typography-paragraph :copyable="{ text: String(record.recordId || '') }" :content="String(record.recordId || '-')" class="mono-cell" />
            </template>
            <template v-else-if="column.key === 'deletedAt' || column.key === 'expireAt'">
              {{ formatDateTime(record[column.key] as string) }}
            </template>
            <template v-else-if="column.key === 'action'">
              <a @click="openSnapshot(record)">查看原始数据</a>
            </template>
          </template>
        </a-table>
      </a-tab-pane>
      <a-tab-pane key="archive" tab="归档库">
        <div class="toolbar">
          <a-button type="primary" @click="loadArchive">刷新</a-button>
          <a-button :disabled="!archiveSelected.length" style="margin-left: 8px" @click="restoreArchive">
            从归档找回
          </a-button>
        </div>
        <a-table
          row-key="id"
          size="middle"
          :loading="archiveLoading"
          :columns="archiveColumns"
          :data-source="archiveData"
          :row-selection="{ selectedRowKeys: archiveSelected, onChange: (keys: (string | number)[]) => (archiveSelected = keys as string[]) }"
          :pagination="archivePagination"
          :scroll="{ y: scrollY }"
          @change="onArchiveTableChange"
        >
          <template #bodyCell="{ column, record, index }">
            <template v-if="column.key === 'index'">
              {{ (archivePagination.current - 1) * archivePagination.pageSize + index + 1 }}
            </template>
            <template v-else-if="column.key === 'recordId'">
              <a-typography-paragraph :copyable="{ text: String(record.recordId || '') }" :content="String(record.recordId || '-')" class="mono-cell" />
            </template>
            <template v-else-if="column.key === 'archivedAt' || column.key === 'deletedAt'">
              {{ formatDateTime(record[column.key] as string) }}
            </template>
            <template v-else-if="column.key === 'action'">
              <a @click="openSnapshot(record)">查看原始数据</a>
            </template>
          </template>
        </a-table>
      </a-tab-pane>
    </a-tabs>

    <a-modal
      v-model:open="snapshotVisible"
      title="原始数据快照"
      width="760px"
      :footer="null"
      destroy-on-close
    >
      <a-descriptions v-if="snapshotMeta" size="small" bordered :column="2" class="snapshot-meta">
        <a-descriptions-item label="表名">{{ snapshotMeta.tableName || '-' }}</a-descriptions-item>
        <a-descriptions-item label="记录名">{{ snapshotMeta.recordName || '-' }}</a-descriptions-item>
        <a-descriptions-item label="关联分组">{{ snapshotMeta.cascadeGroup || '-' }}</a-descriptions-item>
        <a-descriptions-item label="记录 ID" :span="2">
          <a-typography-text :copyable="{ text: String(snapshotMeta.recordId || '') }">
            {{ snapshotMeta.recordId || '-' }}
          </a-typography-text>
        </a-descriptions-item>
      </a-descriptions>

      <div class="snapshot-toolbar">
        <a-space>
          <a-radio-group v-model:value="snapshotView" size="small" button-style="solid">
            <a-radio-button value="fields">字段视图</a-radio-button>
            <a-radio-button value="json">JSON</a-radio-button>
            <a-radio-button value="group">同组明细</a-radio-button>
          </a-radio-group>
          <a-button size="small" type="primary" @click="copySnapshot">复制全部</a-button>
        </a-space>
      </div>

      <div v-if="snapshotView === 'fields'" class="snapshot-fields">
        <a-empty v-if="!snapshotEntries.length" description="无快照数据" />
        <a-descriptions v-else size="small" bordered :column="1">
          <a-descriptions-item v-for="[key, val] in snapshotEntries" :key="key" :label="key">
            <a-typography-paragraph
              :copyable="{ text: formatFieldValue(val) }"
              :content="formatFieldValue(val)"
              class="field-value"
            />
          </a-descriptions-item>
        </a-descriptions>
      </div>
      <pre v-else-if="snapshotView === 'json'" class="snapshot-json">{{ prettySnapshot }}</pre>
      <!-- 同组明细：cascadeGroup 关联的全部记录 -->
      <div v-else class="snapshot-group">
        <a-spin :spinning="groupLoading">
          <a-empty v-if="!groupSnapshots.length" description="该记录无关联的同组数据" />
          <a-collapse v-else :default-active-key="groupSnapshots[0]?.id as string" size="small">
            <a-collapse-panel
              v-for="(row, idx) in groupSnapshots"
              :key="String(row.id ?? idx)"
              :header="`${row.tableName || '表'} · ${row.recordName || '-'}`"
            >
              <a-descriptions size="small" bordered :column="1">
                <a-descriptions-item label="记录 ID">
                  <a-typography-text :copyable="{ text: String(row.recordId || '') }">
                    {{ row.recordId || '-' }}
                  </a-typography-text>
                </a-descriptions-item>
                <a-descriptions-item v-for="[key, val] in snapshotEntriesOf(row)" :key="key" :label="key">
                  <a-typography-paragraph
                    :copyable="{ text: formatFieldValue(val) }"
                    :content="formatFieldValue(val)"
                    class="field-value"
                  />
                </a-descriptions-item>
              </a-descriptions>
            </a-collapse-panel>
          </a-collapse>
        </a-spin>
      </div>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useAutoQuery } from '@/utils/useAutoQuery'
import { useTabSync } from '@/utils/useTabSync'
import { useTableScrollY } from '@/utils/useTableScrollY'
import type { TableColumnsType, TablePaginationConfig } from 'ant-design-vue'
import { message } from 'ant-design-vue'
import { listRecycle, listSnapshots, restoreRecycle, listArchive, restoreArchive as restoreArchiveApi } from '@/api/recycle'
import { formatDateTime } from '@/utils/date'

type RecycleRow = Record<string, unknown>

// 页面内 Tab：深链 ?tab=bin/archive + 切换同步 URL；回收站无独立权限码故全部可见
const { scrollY } = useTableScrollY()
const { activeTab, onTabChange } = useTabSync({
  keys: ['bin', 'archive'] as const,
  defaultKey: 'bin',
})
const loading = ref(false)
const archiveLoading = ref(false)
const tableName = ref('')
const binData = ref<RecycleRow[]>([])
const archiveData = ref<RecycleRow[]>([])
const selectedRowKeys = ref<string[]>([])
const archiveSelected = ref<string[]>([])

const snapshotVisible = ref(false)
const snapshotView = ref<'fields' | 'json' | 'group'>('fields')
const snapshotMeta = ref<RecycleRow | null>(null)
const snapshotObj = ref<Record<string, unknown> | null>(null)
// 同组明细：cascadeGroup 关联的全部记录（含列表隐藏的配置子表）
const groupSnapshots = ref<RecycleRow[]>([])
const groupLoading = ref(false)

async function loadGroupSnapshots() {
  const group = snapshotMeta.value?.cascadeGroup
  if (!group) { message.warning('该记录没有关联分组'); groupSnapshots.value = []; return }
  groupLoading.value = true
  try {
    const { data } = await listSnapshots(String(group))
    groupSnapshots.value = data.result ?? data.data ?? []
  } catch (e: unknown) {
    groupSnapshots.value = []
    message.error('加载同组明细失败：' + ((e as Error)?.message || '请确认后端已重启'))
  } finally {
    groupLoading.value = false
  }
}
// 切到「同组明细」自动加载（watch 比 radio @change 可靠）
watch(snapshotView, (v) => { if (v === 'group') loadGroupSnapshots() })
/** 解析某条快照的字段明细 */
function snapshotEntriesOf(row: RecycleRow): Array<[string, unknown]> {
  try {
    const o = typeof row.snapshotJson === 'string' ? JSON.parse(row.snapshotJson) : (row.snapshotJson || {})
    return o && typeof o === 'object' ? Object.entries(o) : []
  } catch { return [] }
}

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showTotal: (t: number) => `共 ${t} 条`,
})
const archivePagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showTotal: (t: number) => `共 ${t} 条`,
})

const binColumns: TableColumnsType = [
  { title: '序号', key: 'index', width: 64, align: 'center' },
  { title: '表名', dataIndex: 'tableName', key: 'tableName', width: 140 },
  { title: '记录名', dataIndex: 'recordName', key: 'recordName' },
  { title: '记录 ID', dataIndex: 'recordId', key: 'recordId', width: 220, ellipsis: true },
  { title: '删除人', dataIndex: 'deletedByName', key: 'deletedByName', width: 100 },
  { title: '删除时间', dataIndex: 'deletedAt', key: 'deletedAt', width: 170 },
  { title: '到期时间', dataIndex: 'expireAt', key: 'expireAt', width: 170 },
  { title: '操作', key: 'action', width: 120 },
]

const archiveColumns: TableColumnsType = [
  { title: '序号', key: 'index', width: 64, align: 'center' },
  { title: '表名', dataIndex: 'tableName', key: 'tableName', width: 140 },
  { title: '记录名', dataIndex: 'recordName', key: 'recordName' },
  { title: '记录 ID', dataIndex: 'recordId', key: 'recordId', width: 220, ellipsis: true },
  { title: '删除人', dataIndex: 'deletedByName', key: 'deletedByName', width: 100 },
  { title: '归档时间', dataIndex: 'archivedAt', key: 'archivedAt', width: 170 },
  { title: '操作', key: 'action', width: 120 },
]

const snapshotEntries = computed(() => {
  if (!snapshotObj.value) return [] as Array<[string, unknown]>
  return Object.entries(snapshotObj.value)
})

const prettySnapshot = computed(() => {
  if (!snapshotObj.value) {
    const raw = snapshotMeta.value?.snapshotJson
    return typeof raw === 'string' ? raw : JSON.stringify(raw ?? {}, null, 2)
  }
  return JSON.stringify(snapshotObj.value, null, 2)
})

function onSelectChange(keys: (string | number)[]) {
  selectedRowKeys.value = keys as string[]
}

function parseSnapshot(raw: unknown): Record<string, unknown> | null {
  if (raw == null || raw === '') return null
  if (typeof raw === 'object' && !Array.isArray(raw)) return raw as Record<string, unknown>
  if (typeof raw === 'string') {
    try {
      const parsed = JSON.parse(raw)
      return parsed && typeof parsed === 'object' && !Array.isArray(parsed)
        ? (parsed as Record<string, unknown>)
        : { value: parsed }
    } catch {
      return { raw }
    }
  }
  return { value: raw }
}

function formatFieldValue(val: unknown): string {
  if (val === null || val === undefined) return ''
  if (typeof val === 'string') return val
  if (typeof val === 'number' || typeof val === 'boolean') return String(val)
  return JSON.stringify(val, null, 2)
}

function openSnapshot(record: RecycleRow) {
  snapshotMeta.value = record
  snapshotObj.value = parseSnapshot(record.snapshotJson)
  snapshotView.value = 'fields'
  groupSnapshots.value = []
  snapshotVisible.value = true
}

async function copySnapshot() {
  // 同组视图复制整组 JSON（含所有明细），其余复制当前记录快照
  const text = snapshotView.value === 'group'
    ? JSON.stringify(groupSnapshots.value.map((r) => ({
        tableName: r.tableName, recordName: r.recordName, recordId: r.recordId, data: parseSnapshot(r.snapshotJson),
      })), null, 2)
    : prettySnapshot.value
  try {
    await navigator.clipboard.writeText(text)
    message.success('已复制到剪贴板')
  } catch {
    message.error('复制失败，请手动选择文本')
  }
}

async function loadBin() {
  loading.value = true
  try {
    const { data } = await listRecycle({
      pageNo: pagination.current,
      pageSize: pagination.pageSize,
      tableName: tableName.value || undefined,
    })
    const result = (data.result ?? data.data) as { records?: RecycleRow[]; total?: number }
    binData.value = result?.records ?? []
    pagination.total = Number(result?.total ?? 0)
  } finally {
    loading.value = false
  }
}

async function loadArchive() {
  archiveLoading.value = true
  try {
    const { data } = await listArchive({
      pageNo: archivePagination.current,
      pageSize: archivePagination.pageSize,
    })
    const result = (data.result ?? data.data) as { records?: RecycleRow[]; total?: number }
    archiveData.value = result?.records ?? []
    archivePagination.total = Number(result?.total ?? 0)
  } finally {
    archiveLoading.value = false
  }
}

function handleBinSearch() {
  pagination.current = 1
  loadBin()
}
// 表名条件双向绑定，输入后自动查询（防抖 300ms）
const triggerBinSearch = useAutoQuery(tableName, handleBinSearch)
function resetTableName() {
  tableName.value = ''
  triggerBinSearch()
}

function onTableChange(p: TablePaginationConfig) {
  pagination.current = p.current || 1
  pagination.pageSize = p.pageSize || 10
  loadBin()
}

function onArchiveTableChange(p: TablePaginationConfig) {
  archivePagination.current = p.current || 1
  archivePagination.pageSize = p.pageSize || 10
  loadArchive()
}

async function restoreSelected() {
  // 逻辑菜单等成组删除的记录：带 cascadeGroup 连同子配置一起还原
  const groups = binData.value
    .filter((r) => selectedRowKeys.value.includes(String(r.id)))
    .map((r) => r.cascadeGroup).filter(Boolean)
  await restoreRecycle({ ids: selectedRowKeys.value, cascadeGroup: groups[0] as string | undefined })
  message.success('还原成功')
  selectedRowKeys.value = []
  await loadBin()
}

async function restoreArchive() {
  await restoreArchiveApi({ ids: archiveSelected.value })
  message.success('已从归档找回')
  archiveSelected.value = []
  await loadArchive()
}

onMounted(() => {
  loadBin()
  loadArchive()
})
</script>

<style scoped>
.toolbar {
  margin-bottom: 12px;
}
.mono-cell {
  margin-bottom: 0 !important;
  font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace;
  font-size: 12px;
}
.snapshot-meta {
  margin-bottom: 12px;
}
.snapshot-toolbar {
  margin-bottom: 12px;
}
.snapshot-fields {
  max-height: 480px;
  overflow: auto;
}
.snapshot-group {
  max-height: 480px;
  overflow: auto;
}
.field-value {
  margin-bottom: 0 !important;
  white-space: pre-wrap;
  word-break: break-all;
  font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace;
  font-size: 12px;
}
.snapshot-json {
  margin: 0;
  max-height: 480px;
  overflow: auto;
  padding: 12px;
  background: #f7f8fa;
  border-radius: 6px;
  font-size: 12px;
  line-height: 1.5;
  white-space: pre-wrap;
  word-break: break-all;
}
</style>
