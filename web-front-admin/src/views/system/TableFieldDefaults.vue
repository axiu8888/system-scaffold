<template>
  <div class="page">
    <div class="toolbar">
      <div class="toolbar-left">
        <a-form :model="query" layout="inline">
          <a-form-item>
            <a-input
              v-model:value="query.keyword"
              placeholder="字段名 / 描述（输入即查询）"
              allow-clear
              style="width: 240px"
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
        <a-button type="primary" @click="openModal()">新增字段</a-button>
      </div>
    </div>

    <a-alert
      type="info"
      show-icon
      message="这里配置「新建表」弹窗里的默认字段。勾选「默认选中」后，新建表时会自动勾选；停用的字段不再出现。"
      class="tip-alert"
    />

    <a-table
      row-key="id"
      size="middle"
      :loading="loading"
      :columns="columns"
      :data-source="rows"
      :pagination="pagination"
      :scroll="{ y: scrollY }"
      @change="onTableChange"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'columnName'">
          <span class="mono strong">{{ record.columnName }}</span>
        </template>
        <template v-else-if="column.key === 'type'">
          <span class="mono">{{ formatType(record) }}</span>
        </template>
        <template v-else-if="column.key === 'defaultValue'">
          <span class="mono">{{ record.defaultValue || '-' }}</span>
        </template>
        <template v-else-if="column.key === 'defaultSelected'">
          <a-tag v-if="record.defaultSelected" color="blue">默认选中</a-tag>
          <span v-else class="dim">否</span>
        </template>
        <template v-else-if="column.key === 'status'">
          <a-switch
            :checked="record.status === 1"
            checked-children="启用"
            un-checked-children="停用"
            size="small"
            @change="(v: boolean) => toggleStatus(record, v)"
          />
        </template>
        <template v-else-if="column.key === 'action'">
          <a-space>
            <a-button type="link" size="small" @click="openModal(record)">编辑</a-button>
            <a-popconfirm title="确认删除该默认字段？" ok-text="删除" cancel-text="取消" @confirm="remove(record)">
              <a-button type="link" size="small" danger>删除</a-button>
            </a-popconfirm>
          </a-space>
        </template>
      </template>
    </a-table>

    <a-modal
      v-model:open="modalVisible"
      :title="form.id ? '编辑默认字段' : '新增默认字段'"
      :width="720"
      ok-text="保存"
      cancel-text="取消"
      :confirm-loading="submitting"
      @ok="submit"
    >
      <a-form layout="vertical" class="modal-form">
        <a-row :gutter="12">
          <a-col :span="12">
            <a-form-item label="字段名" required>
              <a-input v-model:value="form.columnName" placeholder="例如 create_by" :disabled="!!form.id" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="类型" required>
              <a-select v-model:value="form.dataType" placeholder="选择类型">
                <a-select-option v-for="t in typeOptions" :key="t" :value="t">{{ t }}</a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
        </a-row>
        <a-row :gutter="12">
          <a-col :span="8">
            <a-form-item label="长度/精度">
              <a-input v-model:value="lengthModel" placeholder="如 32 或 10,2" :disabled="!needsParam(form.dataType)" />
            </a-form-item>
          </a-col>
          <a-col :span="16">
            <a-form-item label="默认值">
              <a-input v-model:value="form.defaultValue" placeholder="如 now()，留空表示无" />
            </a-form-item>
          </a-col>
        </a-row>
        <a-form-item label="描述">
          <a-input v-model:value="form.comment" placeholder="字段中文描述" />
        </a-form-item>
        <a-row :gutter="12">
          <a-col :span="8">
            <a-form-item label="排序号">
              <a-input-number v-model:value="form.sortNo" :min="0" style="width: 100%" />
            </a-form-item>
          </a-col>
          <a-col :span="8">
            <a-form-item label="是否可空">
              <a-switch v-model:checked="nullableModel" />
            </a-form-item>
          </a-col>
          <a-col :span="8">
            <a-form-item label="默认选中">
              <a-switch v-model:checked="defaultSelectedModel" />
            </a-form-item>
          </a-col>
        </a-row>
        <div class="form-hint">提示：varchar/char 填长度（如 32）；numeric 填精度（如 10,2）；默认值不能包含分号或 SQL 注释符。</div>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { message } from 'ant-design-vue'
import { useAutoQuery } from '@/utils/useAutoQuery'
import { useTableScrollY } from '@/utils/useTableScrollY'
import {
  changePresetStatus,
  createFieldPreset,
  deleteFieldPreset,
  listFieldPresets,
  updateFieldPreset,
  type FieldPresetItem,
} from '@/api/fieldPreset'

const typeOptions = ['varchar', 'char', 'text', 'int2', 'int4', 'int8', 'numeric', 'bool', 'date', 'timestamp', 'timestamptz', 'jsonb', 'uuid']

const query = reactive({ keyword: '' })
const { scrollY } = useTableScrollY()
const loading = ref(false)
const rows = ref<FieldPresetItem[]>([])
const pagination = reactive({ current: 1, pageSize: 20, total: 0, showSizeChanger: true, showTotal: (t: number) => `共 ${t} 条` })

const columns = [
  { title: '字段名', key: 'columnName', width: 180 },
  { title: '类型', key: 'type', width: 160 },
  { title: '默认值', key: 'defaultValue', width: 120 },
  { title: '描述', dataIndex: 'comment', key: 'comment' },
  { title: '默认选中', key: 'defaultSelected', width: 120 },
  { title: '状态', key: 'status', width: 110 },
  { title: '排序', dataIndex: 'sortNo', key: 'sortNo', width: 70 },
  { title: '操作', key: 'action', width: 150 },
]

async function load() {
  loading.value = true
  try {
    const { data } = await listFieldPresets({ pageNo: pagination.current, pageSize: pagination.pageSize, keyword: query.keyword || undefined })
    const res = (data.result ?? data.data ?? {}) as { records?: FieldPresetItem[]; total?: number }
    rows.value = res.records ?? []
    pagination.total = res.total ?? 0
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  query.keyword = ''
  triggerQuery()
}
function onTableChange(p: { current?: number; pageSize?: number }) {
  pagination.current = p.current ?? 1
  pagination.pageSize = p.pageSize ?? 20
  load()
}

const triggerQuery = useAutoQuery(query, () => {
  pagination.current = 1
  load()
})

function formatType(r: FieldPresetItem) {
  if (r.dataType === 'varchar' || r.dataType === 'char') return `${r.dataType}(${r.length ?? 255})`
  if (r.dataType === 'numeric' && r.precision != null) return `numeric(${r.precision}${r.scale != null ? ',' + r.scale : ''})`
  return r.dataType
}
function needsParam(type: string) {
  return ['varchar', 'char', 'numeric'].includes(type)
}

// ---- 弹窗表单 ----
const modalVisible = ref(false)
const submitting = ref(false)
const form = reactive<FieldPresetItem>({ columnName: '', dataType: 'varchar', nullable: true, defaultSelected: false, sortNo: 0 })
const nullableModel = ref(true)
const defaultSelectedModel = ref(false)
const lengthModel = ref('')

function openModal(record?: FieldPresetItem) {
  if (record) {
    Object.assign(form, record)
    nullableModel.value = record.nullable !== false
    defaultSelectedModel.value = !!record.defaultSelected
    lengthModel.value = record.dataType === 'numeric' && record.precision != null
      ? `${record.precision}${record.scale != null ? ',' + record.scale : ''}`
      : (record.length != null ? String(record.length) : '')
  } else {
    Object.assign(form, { id: undefined, columnName: '', dataType: 'varchar', defaultValue: '', comment: '', sortNo: 0 })
    nullableModel.value = true
    defaultSelectedModel.value = false
    lengthModel.value = ''
  }
  modalVisible.value = true
}

async function submit() {
  form.nullable = nullableModel.value
  form.defaultSelected = defaultSelectedModel.value
  // 解析长度/精度
  form.length = null
  form.precision = null
  form.scale = null
  const parts = (lengthModel.value || '').split(',').map((x) => Number(x.trim())).filter((n) => !isNaN(n))
  if (form.dataType === 'numeric') {
    form.precision = parts[0] ?? null
    form.scale = parts[1] ?? null
  } else if (parts[0] != null) {
    form.length = parts[0]
  }
  submitting.value = true
  try {
    if (form.id) await updateFieldPreset(form)
    else await createFieldPreset(form)
    message.success('保存成功')
    modalVisible.value = false
    load()
  } catch (e: unknown) {
    message.error((e as { message?: string })?.message || '保存失败')
  } finally {
    submitting.value = false
  }
}

async function remove(record: FieldPresetItem) {
  if (!record.id) return
  await deleteFieldPreset(record.id)
  message.success('已删除')
  load()
}

async function toggleStatus(record: FieldPresetItem, checked: boolean) {
  if (!record.id) return
  await changePresetStatus(record.id, checked ? 1 : 0)
  message.success(checked ? '已启用' : '已停用')
  load()
}

load()
</script>

<style scoped>
.toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; gap: 12px; flex-wrap: wrap; }
.toolbar-left, .toolbar-right { display: flex; align-items: center; gap: 8px; }
.tip-alert { margin-bottom: 12px; }
.modal-form { padding-top: 8px; }
.form-hint { color: var(--app-muted); font-size: 12px; }
.mono { font-family: 'SFMono-Regular', Consolas, monospace; }
.strong { font-weight: 600; }
.dim { color: var(--app-muted); }
</style>
