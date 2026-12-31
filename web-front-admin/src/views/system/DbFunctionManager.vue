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
        <a-input
          v-model:value="query.keyword"
          class="keyword-input"
          placeholder="函数名称关键字"
          allow-clear
        />
        <a-button @click="reload"><ReloadOutlined /> 刷新</a-button>
        <a-button v-if="editable" type="primary" @click="openCreate">
          <PlusOutlined /> 新建函数
        </a-button>
        <span class="toolbar-hint">输入关键字自动查询 · 仅允许只读 SQL 函数</span>
      </div>

      <a-table
        row-key="rowKey"
        size="small"
        :columns="columns"
        :data-source="tableRows"
        :loading="loading"
        :pagination="false"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'name'">
            <span class="mono strong">{{ record.name }}</span>
            <span class="mono args">({{ record.arguments || '无参' }})</span>
          </template>
          <template v-else-if="column.key === 'returnType'">
            <span class="mono">{{ record.returnType }}</span>
          </template>
          <template v-else-if="column.key === 'language'">
            <a-tag>{{ record.language }}</a-tag>
          </template>
          <template v-else-if="column.key === 'volatility'">
            <a-tag :color="record.volatility === 'VOLATILE' ? 'default' : 'processing'">
              {{ record.volatility }}
            </a-tag>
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
              <a-button v-if="editable" type="link" size="small" danger @click="requestDrop(record)">
                删除
              </a-button>
            </a-space>
          </template>
        </template>
        <template #empty>
          <a-empty description="该 schema 下暂无函数" :image-size="48" />
        </template>
      </a-table>
    </a-card>

    <!-- 新建函数弹窗 -->
    <a-modal
      v-model:open="formVisible"
      title="新建函数"
      :width="860"
      ok-text="预览执行 SQL"
      cancel-text="取消"
      :confirm-loading="previewing"
      @ok="submitForm"
    >
      <a-alert
        type="warning"
        show-icon
        message="安全限制：仅允许创建 LANGUAGE sql、STABLE/IMMUTABLE 的只读函数，函数体必须是单条无副作用的 SELECT 查询；禁止写表、动态 SQL 及高权限系统调用。也可以在「函数体」中直接粘贴完整的 CREATE FUNCTION 语句，名称、参数、返回类型、易失性会自动识别。"
        class="form-alert"
      />
      <a-form :label-col="{ span: 4 }" :wrapper-col="{ span: 20 }" class="obj-form">
        <a-form-item label="函数名称" required>
          <a-input v-model:value="form.name" placeholder="例如：fn_get_patient_name" />
        </a-form-item>
        <a-form-item label="参数">
          <a-input
            v-model:value="form.arguments"
            placeholder="可选，例如：p_id bigint, p_type varchar(32)"
          />
        </a-form-item>
        <a-form-item label="返回类型" required>
          <a-input
            v-model:value="form.returnType"
            placeholder="例如：text / boolean / TABLE(id bigint, name text)"
          />
        </a-form-item>
        <a-form-item label="易失性" required>
          <a-radio-group v-model:value="form.volatility">
            <a-radio value="IMMUTABLE">IMMUTABLE（相同参数恒定返回）</a-radio>
            <a-radio value="STABLE">STABLE（单条查询内稳定）</a-radio>
          </a-radio-group>
        </a-form-item>
        <a-form-item label="描述">
          <a-input v-model:value="form.comment" placeholder="可选：函数用途说明" />
        </a-form-item>
        <a-form-item label="函数体" required>
          <a-textarea
            v-model:value="form.body"
            :rows="10"
            placeholder="方式一：只填 SELECT 查询，例如 SELECT name FROM biz.biz_patients WHERE id = p_id&#10;方式二：直接粘贴完整 CREATE [OR REPLACE] FUNCTION ... LANGUAGE sql STABLE AS $$ SELECT ... $$; 语句"
            class="sql-area"
          />
          <div class="field-hint block">
            粘贴完整 CREATE FUNCTION 语句时，上方名称/参数/返回类型/易失性可留空，以 SQL 中的定义为准并按同样规则校验。
          </div>
        </a-form-item>
      </a-form>
    </a-modal>

    <!-- 查看定义弹窗 -->
    <a-modal
      v-model:open="detailVisible"
      :title="`函数定义：${currentSchema}.${detailItem?.name || ''}(${detailItem?.arguments || ''})`"
      :width="900"
      :footer="null"
    >
      <a-descriptions v-if="detailItem" size="small" :column="3" class="detail-desc">
        <a-descriptions-item label="返回类型">{{ detailItem.returnType }}</a-descriptions-item>
        <a-descriptions-item label="语言">{{ detailItem.language }}</a-descriptions-item>
        <a-descriptions-item label="易失性">{{ detailItem.volatility }}</a-descriptions-item>
        <a-descriptions-item label="描述" :span="3">{{ detailItem.comment || '-' }}</a-descriptions-item>
      </a-descriptions>
      <div class="preview-label">完整定义：</div>
      <SqlCode :code="detailItem?.definition || ''" />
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
  listFunctions,
  previewSaveFunction,
  saveFunction,
  previewDropFunction,
  dropFunction,
  type SchemaItem,
  type FunctionItem,
  type FunctionSavePayload,
  type FunctionOpPayload,
  type SqlPreview,
} from '@/api/dyntable'
import { useAutoQuery } from '@/utils/useAutoQuery'
import type { ApiResult } from '@/utils/request'

type FunctionRow = FunctionItem & { rowKey: string }

const schemas = ref<SchemaItem[]>([])
const currentSchema = ref('')
const schemaLoading = ref(false)
const rows = ref<FunctionRow[]>([])
const loading = ref(false)
const query = reactive<{ keyword: string }>({ keyword: '' })

const editable = computed(() => schemas.value.find((s) => s.name === currentSchema.value)?.editable ?? false)
const tableRows = computed(() => rows.value.map((r, i) => ({ ...r, rowKey: `${r.name}(${r.arguments})-${i}` })))

const columns = [
  { title: '函数名称', dataIndex: 'name', key: 'name', width: 260 },
  { title: '返回类型', dataIndex: 'returnType', key: 'returnType', width: 170 },
  { title: '语言', dataIndex: 'language', key: 'language', width: 80, align: 'center' },
  { title: '易失性', dataIndex: 'volatility', key: 'volatility', width: 110, align: 'center' },
  { title: '描述', dataIndex: 'comment', key: 'comment', ellipsis: true },
  { title: '操作', key: 'action', width: 140, align: 'center' },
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
    const { data } = await listFunctions(currentSchema.value, query.keyword || undefined)
    rows.value = unwrap(data, [] as FunctionItem[]).map((r) => ({ ...r, rowKey: `${r.name}(${r.arguments})` }))
  } catch (e) {
    message.error('查询函数失败：' + (e as Error).message)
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

// ---- 新建函数 ----
const formVisible = ref(false)
const previewing = ref(false)
const form = reactive<FunctionSavePayload>({
  schema: '',
  name: '',
  arguments: '',
  returnType: '',
  volatility: 'IMMUTABLE',
  body: '',
  comment: '',
})

function openCreate() {
  Object.assign(form, {
    schema: currentSchema.value,
    name: '',
    arguments: '',
    returnType: '',
    volatility: 'IMMUTABLE',
    body: '',
    comment: '',
  })
  formVisible.value = true
}

function isCreateDdl(sql: string): boolean {
  return /^\s*(?:(?:--[^\n]*|\/\*[\s\S]*?\*\/)\s*)*create\b/i.test(sql)
}

async function submitForm() {
  const body = form.body.trim()
  const isDdl = isCreateDdl(body)
  if (!body) {
    message.warning('请填写函数体')
    return
  }
  if (!isDdl && !form.name.trim()) {
    message.warning('请填写函数名称，或在函数体中粘贴完整 CREATE FUNCTION 语句')
    return
  }
  if (!isDdl && !form.returnType.trim()) {
    message.warning('请填写返回类型，或在函数体中粘贴完整 CREATE FUNCTION 语句')
    return
  }
  previewing.value = true
  try {
    const payload: FunctionSavePayload = {
      schema: currentSchema.value,
      name: form.name.trim(),
      arguments: form.arguments.trim(),
      returnType: form.returnType.trim(),
      volatility: form.volatility,
      body: form.body.trim(),
      comment: form.comment?.trim() || undefined,
    }
    const { data } = await previewSaveFunction(payload)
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
const detailItem = ref<FunctionItem | null>(null)
function openDetail(item: FunctionItem) {
  detailItem.value = item
  detailVisible.value = true
}

// ---- 删除 & SQL 预览执行 ----
const previewVisible = ref(false)
const preview = ref<SqlPreview | null>(null)
const executing = ref(false)
let pendingAction: 'save' | 'drop' | null = null
let pendingSave: FunctionSavePayload | null = null
let pendingOp: FunctionOpPayload | null = null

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
  if (pendingAction === 'save') {
    formVisible.value = true
  }
}

async function requestDrop(item: FunctionItem) {
  const payload: FunctionOpPayload = {
    schema: currentSchema.value,
    name: item.name,
    arguments: item.arguments || '',
  }
  try {
    const { data } = await previewDropFunction(payload)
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
      await saveFunction(pendingSave)
      message.success('函数已保存')
      formVisible.value = false
    } else if (pendingAction === 'drop' && pendingOp) {
      await dropFunction(pendingOp)
      message.success('函数已删除')
    }
    previewVisible.value = false
    await loadRows()
  } catch (e) {
    message.error('执行失败：' + (e as Error).message)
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
.keyword-input { width: 220px; }
.toolbar-hint { color: var(--app-text-secondary, #8c8c8c); font-size: 12px; margin-left: 4px; }
.mono { font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace; }
.strong { font-weight: 600; }
.args { color: var(--app-text-secondary, #8c8c8c); }
.form-alert { margin-bottom: 16px; }
.field-hint { color: var(--app-text-secondary, #8c8c8c); font-size: 12px; margin-left: 0; }
.field-hint.block { margin-top: 6px; line-height: 1.6; }
.sql-area { font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace; font-size: 12px; }
.detail-desc { margin-bottom: 12px; }
.preview-label { font-weight: 600; margin: 8px 0; }
.preview-alert { margin-bottom: 12px; white-space: pre-wrap; }
.preview-footer { display: flex; align-items: center; gap: 12px; margin-top: 10px; }
.dim { color: var(--app-text-secondary, #8c8c8c); font-size: 12px; }
</style>
