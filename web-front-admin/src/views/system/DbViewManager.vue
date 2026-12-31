<template>
  <div class="page db-object-page">
    <a-card size="small" :bordered="false">
      <div class="toolbar">
        <a-select
          v-model:value="currentSchema"
          class="schema-select"
          :loading="schemaLoading"
          placeholder="请选择 schema"
          @change="onSchemaChange"
        >
          <a-select-option v-for="s in schemas" :key="s.name" :value="s.name">
            {{ s.name }}{{ s.editable ? '' : ' · 只读' }}
          </a-select-option>
        </a-select>
        <a-select v-model:value="query.kind" class="kind-select" placeholder="视图类型" allow-clear>
          <a-select-option value="">全部类型</a-select-option>
          <a-select-option value="VIEW">普通视图</a-select-option>
          <a-select-option value="MATERIALIZED_VIEW">物化视图</a-select-option>
        </a-select>
        <a-input
          v-model:value="query.keyword"
          class="keyword-input"
          placeholder="视图名称关键字"
          allow-clear
        />
        <a-button @click="reload"><ReloadOutlined /> 刷新</a-button>
        <a-button v-if="editable" type="primary" @click="openCreate">
          <PlusOutlined /> 新建视图
        </a-button>
        <span class="toolbar-hint">输入关键字自动查询 · 仅可编辑 schema 支持新建与删除</span>
      </div>

      <a-table
        row-key="name"
        size="small"
        :columns="columns"
        :data-source="rows"
        :loading="loading"
        :pagination="false"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'name'">
            <span class="mono strong">{{ record.name }}</span>
          </template>
          <template v-else-if="column.key === 'kind'">
            <a-tag :color="record.kind === 'MATERIALIZED_VIEW' ? 'purple' : 'processing'">
              {{ record.kind === 'MATERIALIZED_VIEW' ? '物化视图' : '普通视图' }}
            </a-tag>
          </template>
          <template v-else-if="column.key === 'columnCount'">
            {{ record.columnCount }} 字段
          </template>
          <template v-else-if="column.key === 'estimatedRows'">
            {{ record.kind === 'MATERIALIZED_VIEW' ? record.estimatedRows : '-' }}
          </template>
          <template v-else-if="column.key === 'comment'">
            <a-tooltip v-if="record.comment" :title="record.comment">
              <span class="ellipsis-text">{{ record.comment }}</span>
            </a-tooltip>
            <span v-else>-</span>
          </template>
          <template v-else-if="column.key === 'action'">
            <a-space :size="4">
              <a-button type="link" size="small" @click="openDetail(record)">查看定义</a-button>
              <a-button
                v-if="editable && record.kind === 'MATERIALIZED_VIEW'"
                type="link"
                size="small"
                @click="openRefresh(record)"
              >
                刷新数据
              </a-button>
              <a-button
                v-if="editable"
                type="link"
                size="small"
                danger
                @click="requestDrop(record)"
              >
                删除
              </a-button>
            </a-space>
          </template>
        </template>
        <template #empty>
          <a-empty description="该 schema 下暂无视图" :image-size="48" />
        </template>
      </a-table>
    </a-card>

    <!-- 新建视图弹窗 -->
    <a-modal
      v-model:open="formVisible"
      title="新建视图"
      :width="860"
      ok-text="预览执行 SQL"
      cancel-text="取消"
      :confirm-loading="previewing"
      @ok="submitForm"
    >
      <a-alert
        type="info"
        show-icon
        message="仅允许单条只读 SELECT 查询；不可使用分号、多语句或写操作。视图保存在当前所选 schema 下，受保护 schema 不可创建。也可以在「查询 SQL」中直接粘贴完整的 CREATE [OR REPLACE] [MATERIALIZED] VIEW ... AS SELECT ... 语句，视图名称、类型、替换与 WITH DATA 会自动识别。"
        class="form-alert"
      />
      <a-form :label-col="{ span: 4 }" :wrapper-col="{ span: 20 }" class="obj-form">
        <a-form-item label="视图名称" required>
          <a-input v-model:value="form.name" placeholder="例如：v_devices_bind_patient" />
        </a-form-item>
        <a-form-item label="视图类型" required>
          <a-radio-group v-model:value="form.kind">
            <a-radio value="VIEW">普通视图</a-radio>
            <a-radio value="MATERIALIZED_VIEW">物化视图（存储查询结果）</a-radio>
          </a-radio-group>
        </a-form-item>
        <a-form-item label="替换已有">
          <a-switch v-model:checked="form.replace" />
          <span class="field-hint">已存在同名对象时使用 CREATE OR REPLACE；物化视图会先删除再重建</span>
        </a-form-item>
        <a-form-item v-if="form.kind === 'MATERIALIZED_VIEW'" label="创建时填充">
          <a-switch v-model:checked="form.withData" />
          <span class="field-hint">关闭则使用 WITH NO DATA，创建后需手动刷新数据</span>
        </a-form-item>
        <a-form-item label="描述">
          <a-input v-model:value="form.comment" placeholder="可选：视图用途说明" />
        </a-form-item>
        <a-form-item label="查询 SQL" required>
          <a-textarea
            v-model:value="form.sql"
            :rows="12"
            placeholder="方式一：只填 SELECT 查询&#10;SELECT d.id, d.sn, p.name AS patient_name&#10;FROM biz.biz_devices d&#10;LEFT JOIN biz.biz_device_bind b ON b.sn = d.sn AND b.type = d.type AND b.status = 1&#10;LEFT JOIN biz.biz_patients p ON p.id = b.patient_id AND p.del_flag = 0&#10;方式二：直接粘贴完整 CREATE [OR REPLACE] [MATERIALIZED] VIEW schema.view AS SELECT ... 语句"
            class="sql-area"
          />
          <div class="field-hint block">
            粘贴完整 CREATE VIEW 语句时，上方视图名称/类型/替换/创建时填充可留空，以 SQL 中的定义为准。
          </div>
        </a-form-item>
      </a-form>
    </a-modal>

    <!-- 查看定义弹窗 -->
    <a-modal
      v-model:open="detailVisible"
      :title="`视图定义：${currentSchema}.${detailItem?.name || ''}`"
      :width="900"
      :footer="null"
    >
      <a-descriptions v-if="detailItem" size="small" :column="3" class="detail-desc">
        <a-descriptions-item label="类型">
          {{ detailItem.kind === 'MATERIALIZED_VIEW' ? '物化视图' : '普通视图' }}
        </a-descriptions-item>
        <a-descriptions-item label="字段数">{{ detailItem.columnCount }}</a-descriptions-item>
        <a-descriptions-item label="描述">{{ detailItem.comment || '-' }}</a-descriptions-item>
      </a-descriptions>
      <div class="preview-label">查询定义：</div>
      <SqlCode :code="detailItem?.definition || ''" />
    </a-modal>

    <!-- 刷新物化视图弹窗 -->
    <a-modal
      v-model:open="refreshVisible"
      title="刷新物化视图"
      :width="520"
      ok-text="确认刷新"
      cancel-text="取消"
      :confirm-loading="executing"
      @ok="confirmRefresh"
    >
      <p>
        将执行 <span class="mono">REFRESH MATERIALIZED VIEW {{ currentSchema }}.{{ refreshItem?.name }}</span>，
        重新计算并覆盖物化视图数据。
      </p>
      <a-checkbox v-model:checked="refreshConcurrently">使用 CONCURRENTLY（需已建唯一索引，刷新期间允许并发查询）</a-checkbox>
    </a-modal>

    <!-- SQL 预览与确认弹窗 -->
    <a-modal
      v-model:open="previewVisible"
      title="SQL 预览"
      :width="1000"
      ok-text="确认执行"
      cancel-text="返回修改"
      :confirm-loading="executing"
      @ok="confirmExecute"
      @cancel="onPreviewCancel"
    >
      <a-alert
        v-if="preview?.warning"
        :type="preview.reverseSql || preview.warning.includes('⚠') ? 'warning' : 'info'"
        show-icon
        :message="preview.warning"
        class="preview-alert"
      />
      <div class="preview-label">执行 SQL：</div>
      <SqlCode :code="preview?.sql || ''" />
      <template v-if="preview?.reverseSql">
        <div class="preview-label">回滚 SQL（供参考）：</div>
        <SqlCode :code="preview.reverseSql" reverse />
      </template>
      <div class="preview-footer">
        <a-button size="small" @click="copyText(preview?.sql || '')"><CopyOutlined /> 拷贝</a-button>
        <span class="dim">确认后将在事务内执行，出错自动回滚</span>
      </div>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { message } from 'ant-design-vue'
import {
  CopyOutlined,
  PlusOutlined,
  ReloadOutlined,
} from '@ant-design/icons-vue'
import SqlCode from '@/components/SqlCode.vue'
import {
  listSchemas,
  listViews,
  previewSaveView,
  saveView,
  refreshView,
  previewDropView,
  dropView,
  type SchemaItem,
  type ViewItem,
  type ViewSavePayload,
  type ViewOpPayload,
  type SqlPreview,
} from '@/api/dyntable'
import { useAutoQuery } from '@/utils/useAutoQuery'
import type { ApiResult } from '@/utils/request'

const schemas = ref<SchemaItem[]>([])
const currentSchema = ref('')
const schemaLoading = ref(false)
const rows = ref<ViewItem[]>([])
const loading = ref(false)
const query = reactive<{ keyword: string; kind: string }>({ keyword: '', kind: '' })

const editable = computed(() => schemas.value.find((s) => s.name === currentSchema.value)?.editable ?? false)

const columns = [
  { title: '视图名称', dataIndex: 'name', key: 'name', width: 220 },
  { title: '类型', dataIndex: 'kind', key: 'kind', width: 110, align: 'center' },
  { title: '字段数', dataIndex: 'columnCount', key: 'columnCount', width: 90, align: 'center' },
  { title: '估算行数', dataIndex: 'estimatedRows', key: 'estimatedRows', width: 100, align: 'center' },
  { title: '描述', dataIndex: 'comment', key: 'comment', ellipsis: true },
  { title: '操作', key: 'action', width: 210, align: 'center' },
]

function unwrap<T>(payload: ApiResult<T>, fallback: T): T {
  return payload.result ?? payload.data ?? fallback
}

async function loadSchemas() {
  schemaLoading.value = true
  try {
    const { data } = await listSchemas()
    schemas.value = unwrap(data, [] as SchemaItem[])
    if (!schemas.value.some((s) => s.name === currentSchema.value)) {
      currentSchema.value = schemas.value.find((s) => s.editable)?.name || schemas.value[0]?.name || ''
    }
    await loadRows()
  } catch (e) {
    message.error('加载 schema 失败：' + (e as Error).message)
  } finally {
    schemaLoading.value = false
  }
}

async function loadRows() {
  if (!currentSchema.value) {
    rows.value = []
    return
  }
  loading.value = true
  try {
    const { data } = await listViews(currentSchema.value, query.keyword || undefined, query.kind || undefined)
    rows.value = unwrap(data, [] as ViewItem[])
  } catch (e) {
    message.error('查询视图失败：' + (e as Error).message)
  } finally {
    loading.value = false
  }
}

useAutoQuery(query, loadRows)

function reload() {
  loadRows()
}

function onSchemaChange() {
  loadRows()
}

// ---- 新建视图 ----
const formVisible = ref(false)
const previewing = ref(false)
const form = reactive<ViewSavePayload>({
  schema: '',
  name: '',
  kind: 'VIEW',
  sql: '',
  replace: false,
  withData: true,
  comment: '',
})

function openCreate() {
  Object.assign(form, {
    schema: currentSchema.value,
    name: '',
    kind: 'VIEW',
    sql: '',
    replace: false,
    withData: true,
    comment: '',
  })
  formVisible.value = true
}

function isCreateDdl(sql: string): boolean {
  return /^\s*(?:(?:--[^\n]*|\/\*[\s\S]*?\*\/)\s*)*create\b/i.test(sql)
}

async function submitForm() {
  const sql = form.sql.trim()
  const isDdl = isCreateDdl(sql)
  if (!sql) {
    message.warning('请填写查询 SQL')
    return
  }
  if (!isDdl && !form.name.trim()) {
    message.warning('请填写视图名称，或在查询 SQL 中粘贴完整 CREATE VIEW 语句')
    return
  }
  previewing.value = true
  try {
    const payload: ViewSavePayload = {
      schema: currentSchema.value,
      name: form.name.trim(),
      kind: form.kind,
      sql: form.sql.trim(),
      replace: form.replace,
      withData: form.withData,
      comment: form.comment?.trim() || undefined,
    }
    const { data } = await previewSaveView(payload)
    pendingAction = 'save'
    pendingSave = payload
    pendingOp = null
    applyPreview(unwrap(data, null as SqlPreview | null))
  } catch (e) {
    message.error('预览失败：' + (e as Error).message)
  } finally {
    previewing.value = false
  }
}

// ---- 查看定义 ----
const detailVisible = ref(false)
const detailItem = ref<ViewItem | null>(null)
function openDetail(item: ViewItem) {
  detailItem.value = item
  detailVisible.value = true
}

// ---- 刷新物化视图 ----
const refreshVisible = ref(false)
const refreshItem = ref<ViewItem | null>(null)
const refreshConcurrently = ref(false)
function openRefresh(item: ViewItem) {
  refreshItem.value = item
  refreshConcurrently.value = false
  refreshVisible.value = true
}

// ---- 删除 & SQL 预览执行 ----
const previewVisible = ref(false)
const preview = ref<SqlPreview | null>(null)
const executing = ref(false)
let pendingAction: 'save' | 'drop' | null = null
let pendingSave: ViewSavePayload | null = null
let pendingOp: ViewOpPayload | null = null

function applyPreview(p: SqlPreview | null) {
  if (!p) {
    message.error('预览返回为空')
    return
  }
  preview.value = p
  formVisible.value = false
  previewVisible.value = true
}

function onPreviewCancel() {
  // 返回编辑表单（或关闭删除预览）；不自动执行任何操作
  if (pendingAction === 'save') {
    formVisible.value = true
  }
}

async function requestDrop(item: ViewItem) {
  const payload: ViewOpPayload = { schema: currentSchema.value, name: item.name, kind: item.kind }
  try {
    const { data } = await previewDropView(payload)
    pendingAction = 'drop'
    pendingSave = null
    pendingOp = payload
    applyPreview(unwrap(data, null as SqlPreview | null))
  } catch (e) {
    message.error('预览删除失败：' + (e as Error).message)
  }
}

async function confirmExecute() {
  executing.value = true
  try {
    if (pendingAction === 'save' && pendingSave) {
      await saveView(pendingSave)
      message.success('视图已保存')
      formVisible.value = false
    } else if (pendingAction === 'drop' && pendingOp) {
      await dropView(pendingOp)
      message.success('视图已删除')
    }
    previewVisible.value = false
    await loadRows()
  } catch (e) {
    message.error('执行失败：' + (e as Error).message)
  } finally {
    executing.value = false
  }
}

async function confirmRefresh() {
  if (!refreshItem.value) return
  executing.value = true
  try {
    await refreshView({
      schema: currentSchema.value,
      name: refreshItem.value.name,
      kind: 'MATERIALIZED_VIEW',
      concurrently: refreshConcurrently.value,
    })
    message.success('物化视图已刷新')
    refreshVisible.value = false
    await loadRows()
  } catch (e) {
    message.error('刷新失败：' + (e as Error).message)
  } finally {
    executing.value = false
  }
}

async function copyText(text: string) {
  try {
    await navigator.clipboard.writeText(text)
    message.success('已拷贝 SQL')
  } catch {
    message.warning('浏览器不支持自动拷贝，请手动选择复制')
  }
}

loadSchemas()
</script>

<style scoped>
.db-object-page .toolbar {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}
.db-object-page :deep(.ant-table-cell) { overflow-wrap: anywhere; }
.ellipsis-text {
  display: inline-block;
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  vertical-align: bottom;
}
.schema-select { width: 190px; }
.kind-select { width: 150px; }
.keyword-input { width: 220px; }
.toolbar-hint { color: var(--app-text-secondary, #8c8c8c); font-size: 12px; margin-left: 4px; }
.mono { font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace; }
.strong { font-weight: 600; }
.form-alert { margin-bottom: 16px; }
.field-hint { margin-left: 8px; color: var(--app-text-secondary, #8c8c8c); font-size: 12px; }
.field-hint.block { margin-left: 0; margin-top: 6px; line-height: 1.6; }
.sql-area { font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace; font-size: 12px; }
.detail-desc { margin-bottom: 12px; }
.preview-label { font-weight: 600; margin: 8px 0; }
.preview-alert { margin-bottom: 12px; white-space: pre-wrap; }
.preview-footer { display: flex; align-items: center; gap: 12px; margin-top: 10px; }
.dim { color: var(--app-text-secondary, #8c8c8c); font-size: 12px; }
</style>
