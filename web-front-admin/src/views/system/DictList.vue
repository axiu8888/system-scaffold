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
                  placeholder="名称 / 编码"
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
          :scroll="{ y: scrollY }"
          :custom-row="(record: DictRow) => ({ onClick: () => selectDict(record) })"
          :row-class-name="(record: DictRow) => (record.id === currentDict?.id ? 'row-active' : '')"
          @change="onDictTableChange"
        >
          <template #bodyCell="{ column, record, index }">
            <template v-if="column.key === 'index'">
              {{ (dictPagination.current - 1) * dictPagination.pageSize + index + 1 }}
            </template>
            <template v-else-if="column.key === 'defaultItem'">
              <div class="default-cell">
                <a-switch
                  :checked="record.useDefault === true"
                  checked-children="启用"
                  un-checked-children="停用"
                  size="small"
                  :disabled="!canSetDefault || !record.defaultItemId"
                  @click.stop
                  @change="(checked: boolean) => toggleUseDefault(record, checked)"
                />
                <span class="default-text">{{ record.defaultText || '未设置' }}</span>
              </div>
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
          :scroll="{ y: scrollY }"
          @change="onItemTableChange"
        >
          <template #bodyCell="{ column, record, index }">
            <template v-if="column.key === 'index'">
              {{ (itemPagination.current - 1) * itemPagination.pageSize + index + 1 }}
            </template>
            <template v-else-if="column.key === 'scope'">
              <a-tag :color="record.orgId ? 'blue' : 'default'">{{ record.orgId ? '私有' : '公共' }}</a-tag>
            </template>
            <template v-else-if="column.key === 'status'">
              <a-switch
                :checked="record.status !== 0"
                checked-children="启用"
                un-checked-children="停用"
                size="small"
                :disabled="isReadOnly(record)"
                @click.stop
                @change="(checked: boolean) => toggleItemStatus(record, checked)"
              />
            </template>
            <template v-else-if="column.key === 'default'">
              <a-tag v-if="currentDict?.defaultItemId === record.id" color="gold">默认</a-tag>
              <a v-else-if="canSetDefault && record.status === 1" @click="setDefaultItem(record)">设为默认</a>
            </template>
            <template v-else-if="column.key === 'action'">
              <a-space v-if="!isReadOnly(record)">
                <a @click="openItemModal(record)">编辑</a>
                <a-popconfirm title="确认删除该项？" @confirm="removeItem(record.id)">
                  <a class="danger">删除</a>
                </a-popconfirm>
              </a-space>
              <span v-else class="dim">只读</span>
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
          <a-col :span="24">
            <a-form-item label="启用默认项" name="useDefault">
              <a-switch
                v-model:checked="dictForm.useDefault"
                checked-children="启用"
                un-checked-children="停用"
                :disabled="!canSetDefault"
              />
              <span class="form-tip">开启后，使用该字典的表单默认选中下面指定的项</span>
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="默认项" name="defaultItemId">
              <a-select
                v-model:value="dictForm.defaultItemId"
                allow-clear
                placeholder="选择默认项（需先在右侧添加字典项）"
                :options="defaultItemOptions"
                :disabled="!canSetDefault"
              />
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
          <a-col v-if="canManagePublic" :span="24">
            <a-form-item label="归属">
              <a-radio-group v-model:value="itemForm.orgId">
                <a-radio :value="null">公共（所有机构可见）</a-radio>
                <a-radio :value="currentOrgId">私有（仅本机构）</a-radio>
              </a-radio-group>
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
import { computed, onMounted, reactive, ref } from 'vue'
import { useAutoQuery } from '@/utils/useAutoQuery'
import { useTableScrollY } from '@/utils/useTableScrollY'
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
  getDictItems,
  setDictDefault,
  canManagePublicDict,
} from '@/api/dict'
import { useUserStore } from '@/stores/user'

interface DictRow {
  id?: string
  dictName?: string
  dictCode?: string
  description?: string
  status?: number
  defaultItemId?: string
  useDefault?: boolean
  defaultText?: string
}

interface ItemRow {
  id?: string
  dictId?: string
  itemText?: string
  itemValue?: string
  sortOrder?: number
  status?: number
  /** 归属机构：空=公共项（仅管理员可改），非空=本机构私有项 */
  orgId?: string | null
}

const { scrollY } = useTableScrollY()
const dictLoading = ref(false)
const itemLoading = ref(false)
const dicts = ref<DictRow[]>([])
const items = ref<ItemRow[]>([])
const currentDict = ref<DictRow | null>(null)
const defaultItemOptions = ref<{ label: string; value: string }[]>([])

const userStore = useUserStore()
/** 「设置默认项」按钮权限 */
const canSetDefault = computed(() => userStore.hasAuth('sys:dict:default'))
/** 当前用户是否可维护公共字典项（超管或系统管理员角色） */
const canManagePublic = ref(false)
/** 当前用户机构ID（管理员新增私有项时用） */
const currentOrgId = computed(() => String(userStore.userInfo?.orgId || ''))
/** 公共项且非管理员 → 只读 */
function isReadOnly(row: ItemRow): boolean {
  return !row.orgId && !canManagePublic.value
}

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
  { title: '默认项', key: 'defaultItem', width: 180 },
  { title: '状态', key: 'status', width: 88, align: 'center' },
  { title: '操作', key: 'action', width: 120, align: 'center' },
]

const itemColumns: TableColumnsType = [
  { title: '序号', key: 'index', width: 64, align: 'center' },
  { title: '文本', dataIndex: 'itemText', key: 'itemText' },
  { title: '值', dataIndex: 'itemValue', key: 'itemValue' },
  { title: '归属', key: 'scope', width: 90, align: 'center' },
  { title: '默认', key: 'default', width: 96, align: 'center' },
  { title: '排序', dataIndex: 'sortOrder', key: 'sortOrder', width: 80 },
  { title: '状态', key: 'status', width: 88, align: 'center' },
  { title: '操作', key: 'action', width: 120, align: 'center' },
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
  Object.assign(
    dictForm,
    {
      id: undefined,
      dictName: '',
      dictCode: '',
      description: '',
      status: 1,
      useDefault: false,
      defaultItemId: undefined,
    },
    record || {},
  )
  dictVisible.value = true
  loadDefaultItemOptions()
}

/** 弹窗里的「默认项」下拉：取该字典当前启用的项 */
async function loadDefaultItemOptions() {
  const code = dictForm.dictCode
  if (!code) {
    defaultItemOptions.value = []
    return
  }
  const { data } = await getDictItems(code)
  const payload = (data.result ?? data.data) as
    | { items?: { id?: string; itemText?: string }[] }
    | undefined
  defaultItemOptions.value = (payload?.items ?? [])
    .filter((i) => i.id && i.itemText)
    .map((i) => ({ label: String(i.itemText), value: String(i.id) }))
}

/** 字典列表刷新后，把左侧选中的字典同步成最新的一份（默认项/开关会变） */
function syncCurrentDict() {
  const id = currentDict.value?.id
  if (!id) return
  currentDict.value = dicts.value.find((d) => d.id === id) || currentDict.value
}

/** 切换「启用默认项」开关；默认项本身保留，只是暂时不生效 */
async function toggleUseDefault(record: DictRow, checked: boolean) {
  if (!record.id) return
  await setDictDefault({
    dictId: record.id,
    defaultItemId: record.defaultItemId,
    useDefault: checked,
  })
  record.useDefault = checked
  message.success(checked ? '已启用默认项' : '已停用默认项')
  await loadDicts()
  syncCurrentDict()
}

/** 把某个字典项设为默认项，并自动打开开关 */
async function setDefaultItem(record: ItemRow) {
  const dictId = currentDict.value?.id
  if (!record.id || !dictId) return
  await setDictDefault({
    dictId,
    defaultItemId: record.id,
    useDefault: true,
  })
  message.success('已设为默认项')
  await loadDicts()
  syncCurrentDict()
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
  const useDefault = dictForm.useDefault === true
  const defaultItemId = dictForm.defaultItemId
  // 默认项不走 edit 接口：edit 会绕过校验直接写库，统一交给 setDefault 处理
  const payload: Record<string, unknown> = { ...dictForm }
  delete payload.useDefault
  delete payload.defaultItemId
  if (dictForm.id) await updateDict(payload)
  else await createDict(payload)
  if (dictForm.id && canSetDefault.value) {
    await setDictDefault({ dictId: dictForm.id, defaultItemId, useDefault })
  }
  message.success('保存成功')
  dictVisible.value = false
  await loadDicts()
  syncCurrentDict()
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
    { id: undefined, itemText: '', itemValue: '', sortOrder: 0, status: 1, orgId: null, dictId: currentDict.value?.id },
    record || {},
  )
  itemVisible.value = true
}

async function toggleItemStatus(record: ItemRow, checked: boolean) {
  if (!record.id) return
  await changeItemStatus(record.id, checked ? 1 : 0)
  record.status = checked ? 1 : 0
  message.success(checked ? '已启用' : '已停用')
  // 停用默认项时后端会清掉默认项引用，字典列要跟着刷新
  await loadDicts()
  syncCurrentDict()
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
  // 删除的若是默认项，后端会清掉引用，字典列要跟着刷新
  await loadDicts()
  syncCurrentDict()
}

async function loadCanManagePublic() {
  try {
    const { data } = await canManagePublicDict()
    canManagePublic.value = (data.result ?? data.data) === true
  } catch {
    canManagePublic.value = false
  }
}

onMounted(() => {
  loadDicts()
  loadCanManagePublic()
})
</script>

<style scoped>
.toolbar {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
  align-items: center;
}
.danger {
  color: #ff4d4f;
}
.default-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}
.default-text {
  color: #666;
  font-size: 12px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.form-tip {
  margin-left: 12px;
  color: #999;
  font-size: 12px;
}
:deep(.row-active) td {
  background: var(--app-primary-soft, #eff6ff) !important;
}
</style>
