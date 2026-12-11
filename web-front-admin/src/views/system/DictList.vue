<template>
  <div class="page">
    <a-row :gutter="16">
      <a-col :span="10">
        <div class="toolbar">
          <div class="toolbar-left">
            <a-form :model="dictQuery" layout="inline">
              <a-form-item>
                <a-input
                  v-model:value="dictQuery.keyword"
                  placeholder="名称 / 编码（输入即查询）"
                  allow-clear
                  style="width: 160px"
                />
              </a-form-item>
              <a-form-item>
                <a-space>
                  <a-button @click="resetDictQuery">重置</a-button>
                </a-space>
              </a-form-item>
            </a-form>
          </div>
          <div class="toolbar-right">
            <a-button type="primary" @click="openDictModal()">新增字典</a-button>
          </div>
        </div>
        <a-table
          row-key="id"
          size="middle"
          :loading="dictLoading"
          :columns="dictColumns"
          :data-source="dicts"
          :pagination="dictPagination"
          :custom-row="(record: DictRow) => ({ onClick: () => selectDict(record) })"
          :row-class-name="(record: DictRow) => (record.id === currentDict?.id ? 'row-active' : '')"
          @change="onDictTableChange"
        >
          <template #bodyCell="{ column, record, index }">
            <template v-if="column.key === 'index'">
              {{ (dictPagination.current - 1) * dictPagination.pageSize + index + 1 }}
            </template>
            <template v-else-if="column.key === 'status'">
              <a-switch
                :checked="record.status !== 0"
                checked-children="启用"
                un-checked-children="停用"
                size="small"
                @click.stop
                @change="(checked: boolean) => toggleDictStatus(record, checked)"
              />
            </template>
            <template v-else-if="column.key === 'action'">
              <a-space>
                <a @click.stop="openDictModal(record)">编辑</a>
                <a-popconfirm title="确认删除该字典？" @confirm="removeDict(record.id)">
                  <a class="danger" @click.stop>删除</a>
                </a-popconfirm>
              </a-space>
            </template>
          </template>
        </a-table>
      </a-col>
      <a-col :span="14">
        <div class="toolbar">
          <div class="toolbar-left">
            <span>字典项：{{ currentDict?.dictName || '请选择左侧字典' }}</span>
          </div>
          <div class="toolbar-right">
            <a-button type="primary" :disabled="!currentDict" @click="openItemModal()">新增项</a-button>
          </div>
        </div>
        <a-table
          row-key="id"
          size="middle"
          :loading="itemLoading"
          :columns="itemColumns"
          :data-source="items"
          :pagination="itemPagination"
          @change="onItemTableChange"
        >
          <template #bodyCell="{ column, record, index }">
            <template v-if="column.key === 'index'">
              {{ (itemPagination.current - 1) * itemPagination.pageSize + index + 1 }}
            </template>
            <template v-else-if="column.key === 'status'">
              <a-switch
                :checked="record.status !== 0"
                checked-children="启用"
                un-checked-children="停用"
                size="small"
                @click.stop
                @change="(checked: boolean) => toggleItemStatus(record, checked)"
              />
            </template>
            <template v-else-if="column.key === 'action'">
              <a-space>
                <a @click="openItemModal(record)">编辑</a>
                <a-popconfirm title="确认删除该项？" @confirm="removeItem(record.id)">
                  <a class="danger">删除</a>
                </a-popconfirm>
              </a-space>
            </template>
          </template>
        </a-table>
      </a-col>
    </a-row>

    <a-modal v-model:open="dictVisible" :title="dictForm.id ? '编辑字典' : '新增字典'" width="680px" @ok="saveDict">
      <a-form layout="horizontal" :model="dictForm" class="modal-form" :label-col="{ flex: '88px' }" :wrapper-col="{ flex: 'auto' }">
        <a-row :gutter="16">
          <a-col :span="24">
            <a-form-item label="字典名称" name="dictName" required>
              <a-input v-model:value="dictForm.dictName" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="字典编码" name="dictCode" required>
              <a-input v-model:value="dictForm.dictCode" :disabled="!!dictForm.id" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="描述" name="description">
              <a-textarea v-model:value="dictForm.description" :rows="5" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="状态" name="status">
              <a-radio-group v-model:value="dictForm.status">
                <a-radio :value="1">启用</a-radio>
                <a-radio :value="0">停用</a-radio>
              </a-radio-group>
            </a-form-item>
          </a-col>
        </a-row>
      </a-form>
    </a-modal>

    <a-modal v-model:open="itemVisible" :title="itemForm.id ? '编辑字典项' : '新增字典项'" width="680px" @ok="saveItem">
      <a-form layout="horizontal" :model="itemForm" class="modal-form" :label-col="{ flex: '88px' }" :wrapper-col="{ flex: 'auto' }">
        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="显示文本" name="itemText" required>
              <a-input v-model:value="itemForm.itemText" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="存库值" name="itemValue" required>
              <a-input v-model:value="itemForm.itemValue" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="排序" name="sortOrder">
              <a-input-number v-model:value="itemForm.sortOrder" style="width: 100%" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="状态" name="status">
              <a-radio-group v-model:value="itemForm.status">
                <a-radio :value="1">启用</a-radio>
                <a-radio :value="0">停用</a-radio>
              </a-radio-group>
            </a-form-item>
          </a-col>
        </a-row>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useAutoQuery } from '@/utils/useAutoQuery'
import type { TableColumnsType, TablePaginationConfig } from 'ant-design-vue'
import { message } from 'ant-design-vue'
import {
  listDicts,
  createDict,
  updateDict,
  deleteDict,
  changeDictStatus,
  listDictItems,
  createDictItem,
  updateDictItem,
  deleteDictItem,
  changeItemStatus,
} from '@/api/dict'

interface DictRow {
  id?: string
  dictName?: string
  dictCode?: string
  description?: string
  status?: number
}

interface ItemRow {
  id?: string
  dictId?: string
  itemText?: string
  itemValue?: string
  sortOrder?: number
  status?: number
}

const dictLoading = ref(false)
const itemLoading = ref(false)
const dicts = ref<DictRow[]>([])
const items = ref<ItemRow[]>([])
const currentDict = ref<DictRow | null>(null)

const dictVisible = ref(false)
const itemVisible = ref(false)
const dictForm = reactive<DictRow>({})
const itemForm = reactive<ItemRow>({})
const dictQuery = reactive({ keyword: '' })

const dictPagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showTotal: (t: number) => `共 ${t} 条`,
})

const itemPagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showTotal: (t: number) => `共 ${t} 条`,
})

const dictColumns: TableColumnsType = [
  { title: '序号', key: 'index', width: 64, align: 'center' },
  { title: '名称', dataIndex: 'dictName', key: 'dictName' },
  { title: '编码', dataIndex: 'dictCode', key: 'dictCode' },
  { title: '状态', key: 'status', width: 88, align: 'center' },
  { title: '操作', key: 'action', width: 120 },
]

const itemColumns: TableColumnsType = [
  { title: '序号', key: 'index', width: 64, align: 'center' },
  { title: '文本', dataIndex: 'itemText', key: 'itemText' },
  { title: '值', dataIndex: 'itemValue', key: 'itemValue' },
  { title: '排序', dataIndex: 'sortOrder', key: 'sortOrder', width: 80 },
  { title: '状态', key: 'status', width: 88, align: 'center' },
  { title: '操作', key: 'action', width: 120 },
]

async function loadDicts() {
  dictLoading.value = true
  try {
    const kw = dictQuery.keyword.trim() || undefined
    const { data } = await listDicts({
      pageNo: dictPagination.current,
      pageSize: dictPagination.pageSize,
      dictName: kw,
      dictCode: kw,
    })
    const result = (data.result ?? data.data) as { records?: DictRow[]; total?: number } | undefined
    dicts.value = result?.records ?? []
    dictPagination.total = Number(result?.total || 0)
  } finally {
    dictLoading.value = false
  }
}

async function loadItems() {
  if (!currentDict.value?.id) {
    items.value = []
    itemPagination.total = 0
    return
  }
  itemLoading.value = true
  try {
    const { data } = await listDictItems({
      dictId: currentDict.value.id,
      pageNo: itemPagination.current,
      pageSize: itemPagination.pageSize,
    })
    const result = (data.result ?? data.data) as { records?: ItemRow[]; total?: number } | undefined
    items.value = result?.records ?? []
    itemPagination.total = Number(result?.total || 0)
  } finally {
    itemLoading.value = false
  }
}

function handleDictSearch() {
  dictPagination.current = 1
  loadDicts()
}

// 字典表查询条件双向绑定，输入后自动查询（防抖 300ms）
const triggerDictSearch = useAutoQuery(dictQuery, handleDictSearch)
function resetDictQuery() {
  dictQuery.keyword = ''
  triggerDictSearch()
}

function onDictTableChange(pag: TablePaginationConfig) {
  dictPagination.current = pag.current || 1
  dictPagination.pageSize = pag.pageSize || 10
  loadDicts()
}

function onItemTableChange(pag: TablePaginationConfig) {
  itemPagination.current = pag.current || 1
  itemPagination.pageSize = pag.pageSize || 10
  loadItems()
}

function selectDict(record: DictRow) {
  currentDict.value = record
  itemPagination.current = 1
  loadItems()
}

function openDictModal(record?: DictRow) {
  Object.assign(dictForm, { id: undefined, dictName: '', dictCode: '', description: '', status: 1 }, record || {})
  dictVisible.value = true
}

async function toggleDictStatus(record: DictRow, checked: boolean) {
  if (!record.id) return
  await changeDictStatus(record.id, checked ? 1 : 0)
  record.status = checked ? 1 : 0
  message.success(checked ? '已启用' : '已停用')
}

async function saveDict() {
  if (!dictForm.dictName || !dictForm.dictCode) {
    message.warning('请填写名称和编码')
    return
  }
  if (dictForm.id) await updateDict(dictForm)
  else await createDict(dictForm)
  message.success('保存成功')
  dictVisible.value = false
  await loadDicts()
}

async function removeDict(id?: string) {
  if (!id) return
  await deleteDict(id)
  message.success('已删除')
  if (currentDict.value?.id === id) {
    currentDict.value = null
    items.value = []
    itemPagination.total = 0
  }
  await loadDicts()
}

function openItemModal(record?: ItemRow) {
  Object.assign(
    itemForm,
    { id: undefined, itemText: '', itemValue: '', sortOrder: 0, status: 1, dictId: currentDict.value?.id },
    record || {},
  )
  itemVisible.value = true
}

async function toggleItemStatus(record: ItemRow, checked: boolean) {
  if (!record.id) return
  await changeItemStatus(record.id, checked ? 1 : 0)
  record.status = checked ? 1 : 0
  message.success(checked ? '已启用' : '已停用')
}

async function saveItem() {
  if (!itemForm.itemText || !itemForm.itemValue) {
    message.warning('请填写文本和值')
    return
  }
  itemForm.dictId = currentDict.value?.id
  if (itemForm.id) await updateDictItem(itemForm)
  else await createDictItem(itemForm)
  message.success('保存成功')
  itemVisible.value = false
  await loadItems()
}

async function removeItem(id?: string) {
  if (!id) return
  await deleteDictItem(id)
  message.success('已删除')
  await loadItems()
}

onMounted(loadDicts)
</script>

<style scoped>
.toolbar {
  margin-bottom: 12px;
  display: flex;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
  align-items: center;
}
.danger {
  color: #ff4d4f;
}
:deep(.row-active) td {
  background: #e6f4ff !important;
}
</style>
