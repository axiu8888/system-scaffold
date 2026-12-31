<template>
  <div class="page">
    <div class="toolbar">
      <div class="toolbar-left">
        <a-form :model="query" layout="inline">
          <a-form-item>
            <a-input
              v-model:value="query.orgName"
              placeholder="机构名称"
              allow-clear
              style="width: 200px"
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
        <a-space>
          <a-button @click="expandAll">展开全部</a-button>
          <a-button @click="collapseAll">收起全部</a-button>
          <a-button type="primary" @click="openModal()">新增机构</a-button>
        </a-space>
      </div>
    </div>

    <a-table
      row-key="id"
      size="middle"
      :loading="loading"
      :columns="columns"
      :data-source="dataSource"
      :pagination="false"
      :scroll="{ y: scrollY }"
      :expand-icon-column-index="1"
      v-model:expandedRowKeys="expandedRowKeys"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'index'">
          <span class="serial-no">{{ serialMap.get(record.id!) ?? '' }}</span>
        </template>
        <template v-else-if="column.key === 'orgName'">
          <span class="name-cell">
            <component :is="resolveIcon(record.icon)" class="org-icon" />
            {{ record.orgName }}
          </span>
        </template>
        <template v-else-if="column.key === 'orgCategory'">
          {{ categoryLabel(record.orgCategory) }}
        </template>
        <template v-else-if="column.key === 'status'">
          <a-tag :color="record.status === 1 ? 'green' : 'default'">
            {{ record.status === 1 ? '启用' : '停用' }}
          </a-tag>
        </template>
        <template v-else-if="column.key === 'action'">
          <a-space wrap>
            <a-tooltip v-if="record.children?.length" title="展开下级">
              <a class="action-icon" @click="expandChildren(record)">
                <PlusSquareOutlined />
              </a>
            </a-tooltip>
            <a-tooltip v-if="record.children?.length" title="收起下级">
              <a class="action-icon" @click="collapseChildren(record)">
                <MinusSquareOutlined />
              </a>
            </a-tooltip>
            <a @click="openModal(record, true)">新增子级</a>
            <a @click="openModal(record)">编辑</a>
            <a-popconfirm title="确认删除该机构？" @confirm="handleDelete(record.id)">
              <a class="danger">删除</a>
            </a-popconfirm>
          </a-space>
        </template>
      </template>
    </a-table>

    <a-modal
      v-model:open="visible"
      :title="form.id ? '编辑机构' : '新增机构'"
      :confirm-loading="saving"
      width="760px"
      destroy-on-close
      @ok="handleSave"
    >
      <a-form layout="horizontal" :model="form" class="modal-form" :label-col="{ flex: '80px' }" :wrapper-col="{ flex: 'auto' }">
        <a-row :gutter="16">
          <a-col :span="24"><div class="modal-section">基本信息</div></a-col>
          <a-col :span="12">
            <a-form-item label="机构名称" name="orgName" required>
              <a-input v-model:value="form.orgName" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="上级机构" name="parentId">
              <a-tree-select
                v-model:value="form.parentId"
                allow-clear
                tree-default-expand-all
                placeholder="空则为顶级"
                :tree-data="treeSelectData"
                :field-names="{ label: 'orgName', value: 'id', children: 'children' }"
              />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="机构类型" name="orgCategory" required>
              <a-select v-model:value="form.orgCategory" placeholder="请选择" :options="categoryOptions" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="图标" name="icon">
              <a-select v-model:value="form.icon" allow-clear placeholder="选择图标" :options="iconOptions">
                <template #option="{ value, label }">
                  <span class="name-cell">
                    <component :is="resolveIcon(value)" />
                    {{ label }}
                  </span>
                </template>
              </a-select>
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="机构编码" name="orgCode">
              <a-input v-model:value="form.orgCode" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="简称" name="orgNameAbbr">
              <a-input v-model:value="form.orgNameAbbr" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="排序" name="sortOrder">
              <a-input-number v-model:value="form.sortOrder" style="width: 100%" :min="0" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="状态" name="status">
              <a-radio-group v-model:value="form.status">
                <a-radio :value="1">启用</a-radio>
                <a-radio :value="0">停用</a-radio>
              </a-radio-group>
            </a-form-item>
          </a-col>

          <a-col :span="24"><div class="modal-section">联系信息</div></a-col>
          <a-col :span="12">
            <a-form-item label="地址" name="address">
              <a-input v-model:value="form.address" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="电话" name="mobile">
              <a-input v-model:value="form.mobile" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="备注" name="memo">
              <a-textarea v-model:value="form.memo" :rows="5" />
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
import type { TableColumnsType } from 'ant-design-vue'
import { message } from 'ant-design-vue'
import {
  ApartmentOutlined,
  BankOutlined,
  ClusterOutlined,
  HomeOutlined,
  MedicineBoxOutlined,
  MinusSquareOutlined,
  PlusSquareOutlined,
  ShopOutlined,
  TeamOutlined,
} from '@ant-design/icons-vue'
import { createOrg, deleteOrg, listOrgTree, updateOrg } from '@/api/org'
import { fetchDictOptions } from '@/api/dict'

interface OrgRow {
  id?: string
  parentId?: string
  orgName?: string
  orgNameAbbr?: string
  orgCategory?: string
  orgCode?: string
  sortOrder?: number
  status?: number
  address?: string
  mobile?: string
  memo?: string
  icon?: string
  children?: OrgRow[]
}

const iconMap: Record<string, unknown> = {
  BankOutlined,
  ClusterOutlined,
  HomeOutlined,
  ApartmentOutlined,
  MedicineBoxOutlined,
  ShopOutlined,
  TeamOutlined,
}

const iconOptions = [
  { value: 'BankOutlined', label: '银行/机构' },
  { value: 'MedicineBoxOutlined', label: '医院' },
  { value: 'ApartmentOutlined', label: '科室' },
  { value: 'ClusterOutlined', label: '病区' },
  { value: 'HomeOutlined', label: '首页' },
  { value: 'ShopOutlined', label: '门店' },
  { value: 'TeamOutlined', label: '团队' },
]

const { scrollY } = useTableScrollY()
const loading = ref(false)
const saving = ref(false)
const visible = ref(false)
const dataSource = ref<OrgRow[]>([])
const expandedRowKeys = ref<string[]>([])
const categoryOptions = ref<{ label: string; value: string }[]>([])
/** org_category 字典的默认项（字典启用「默认项」时才有值） */
const categoryDefault = ref<string | undefined>()
const query = reactive({ orgName: '' })
const form = reactive<OrgRow>({
  status: 1,
  sortOrder: 0,
  orgCategory: 'hospital',
  icon: 'BankOutlined',
})

const columns: TableColumnsType = [
  { title: '序号', key: 'index', width: 88, align: 'left', ellipsis: true },
  { title: '机构名称', dataIndex: 'orgName', key: 'orgName' },
  { title: '类型', dataIndex: 'orgCategory', key: 'orgCategory', width: 100 },
  { title: '编码', dataIndex: 'orgCode', key: 'orgCode', width: 140 },
  { title: '排序', dataIndex: 'sortOrder', key: 'sortOrder', width: 80 },
  { title: '状态', dataIndex: 'status', key: 'status', width: 90 },
  { title: '操作', key: 'action', width: 280, align: 'center' },
]

/** 层级序号：1 / 1.1 / 1.2 / 2 ... */
const serialMap = computed(() => {
  const map = new Map<string, string>()
  const walk = (nodes: OrgRow[], prefix = '') => {
    nodes.forEach((n, i) => {
      const no = prefix ? `${prefix}.${i + 1}` : `${i + 1}`
      if (n.id) map.set(n.id, no)
      if (n.children?.length) walk(n.children, no)
    })
  }
  walk(dataSource.value)
  return map
})

/** 编辑时，自身及所有后代都不能作为上级机构，否则会形成层级环 */
const forbiddenParentIds = computed<Set<string>>(() => {
  const ids = new Set<string>()
  if (!form.id) return ids
  const collectDescendants = (nodes: OrgRow[]) => {
    for (const n of nodes) {
      if (n.id) ids.add(n.id)
      if (n.children?.length) collectDescendants(n.children)
    }
  }
  const findSelf = (nodes: OrgRow[]): boolean => {
    for (const n of nodes) {
      if (n.id === form.id) {
        if (n.id) ids.add(n.id)
        if (n.children?.length) collectDescendants(n.children)
        return true
      }
      if (n.children?.length && findSelf(n.children)) return true
    }
    return false
  }
  findSelf(dataSource.value)
  return ids
})

const treeSelectData = computed(() => {
  const markDisabled = (nodes: OrgRow[]): OrgRow[] =>
    nodes.map((n) => ({
      ...n,
      disabled: n.id ? forbiddenParentIds.value.has(n.id) : false,
      children: n.children ? markDisabled(n.children) : undefined,
    }))
  return markDisabled(dataSource.value)
})

function resolveIcon(name?: string) {
  return (name && iconMap[name]) || ApartmentOutlined
}

function categoryLabel(value?: string) {
  return categoryOptions.value.find((i) => i.value === value)?.label || value || '-'
}

function unwrapTree(payload: unknown): OrgRow[] {
  if (Array.isArray(payload)) return payload as OrgRow[]
  return []
}

async function loadCategories() {
  try {
    const { options, defaultValue } = await fetchDictOptions('org_category', false)
    categoryOptions.value = options.map((o) => ({ label: o.label, value: String(o.value) }))
    // 字典开了「默认项」就用它预填机构类型
    categoryDefault.value = defaultValue as string | undefined
  } catch {
    categoryOptions.value = [
      { label: '医院', value: 'hospital' },
      { label: '科室', value: 'department' },
      { label: '病区', value: 'ward' },
    ]
  }
}

/** 默认只展开第一层：顶层中有子项的节点 */
function collectFirstLevelIds(nodes: OrgRow[]): string[] {
  return nodes.filter((n) => n.children?.length && n.id).map((n) => n.id!)
}

function collectExpandableIds(nodes: OrgRow[]): string[] {
  const ids: string[] = []
  const walk = (list: OrgRow[]) => {
    for (const n of list) {
      if (n.children?.length) {
        if (n.id) ids.push(n.id)
        walk(n.children)
      }
    }
  }
  walk(nodes)
  return ids
}

function expandAll() {
  expandedRowKeys.value = collectExpandableIds(dataSource.value)
}

function collapseAll() {
  expandedRowKeys.value = []
}

function expandChildren(record: OrgRow) {
  const ids = collectExpandableIds([record])
  if (!ids.length) return
  expandedRowKeys.value = Array.from(new Set([...expandedRowKeys.value, ...ids]))
}

function collapseChildren(record: OrgRow) {
  const ids = new Set(collectExpandableIds([record]))
  if (!ids.size) return
  expandedRowKeys.value = expandedRowKeys.value.filter((id) => !ids.has(id))
}

async function loadData() {
  loading.value = true
  try {
    const { data } = await listOrgTree({ orgName: query.orgName || undefined })
    let tree = unwrapTree(data.result ?? data.data)
    if (query.orgName) {
      const kw = query.orgName
      // 命中节点：整棵子树原样保留（含所有下级）；未命中节点：仅当有命中后代时保留，作为祖先链
      const filter = (nodes: OrgRow[]): OrgRow[] =>
        nodes.reduce<OrgRow[]>((acc, n) => {
          if ((n.orgName || '').includes(kw)) {
            acc.push(n)
            return acc
          }
          const children = n.children?.length ? filter(n.children) : []
          if (children.length) {
            acc.push({ ...n, children })
          }
          return acc
        }, [])
      tree = filter(tree)
    }
    dataSource.value = tree
    // 有搜索时展开命中分支便于查看；无搜索时默认只展开第一层
    expandedRowKeys.value = query.orgName ? collectExpandableIds(tree) : collectFirstLevelIds(tree)
  } catch (e: unknown) {
    message.error((e as Error)?.message || '加载机构失败')
  } finally {
    loading.value = false
  }
}

// 树查询：条件双向绑定，输入后自动刷新树（防抖 300ms）
const triggerSearch = useAutoQuery(query, loadData)
function resetQuery() {
  query.orgName = ''
  triggerSearch()
}

function openModal(record?: OrgRow, asChild = false) {
  Object.assign(form, {
    id: undefined,
    parentId: undefined,
    orgName: '',
    orgNameAbbr: '',
    orgCategory: categoryDefault.value || 'hospital',
    orgCode: '',
    sortOrder: 0,
    status: 1,
    address: '',
    mobile: '',
    memo: '',
    icon: 'BankOutlined',
  })
  if (record && asChild) {
    form.parentId = record.id
    form.orgCategory = 'department'
    form.icon = 'ApartmentOutlined'
  } else if (record) {
    Object.assign(form, {
      id: record.id,
      parentId: record.parentId && record.parentId !== '0' ? record.parentId : undefined,
      orgName: record.orgName,
      orgNameAbbr: record.orgNameAbbr,
      orgCategory: record.orgCategory || 'hospital',
      orgCode: record.orgCode,
      sortOrder: record.sortOrder ?? 0,
      status: record.status ?? 1,
      address: record.address,
      mobile: record.mobile,
      memo: record.memo,
      icon: record.icon || 'BankOutlined',
    })
  }
  visible.value = true
}

async function handleSave() {
  if (!form.orgName?.trim()) {
    message.warning('请填写机构名称')
    return
  }
  if (!form.orgCategory) {
    message.warning('请选择机构类型')
    return
  }
  if (form.parentId && forbiddenParentIds.value.has(form.parentId)) {
    message.warning('上级机构不能选择自身或其下级机构')
    return
  }
  saving.value = true
  try {
    const payload = {
      ...form,
      parentId: form.parentId || '0',
    }
    if (form.id) await updateOrg(payload)
    else await createOrg(payload)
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
  try {
    await deleteOrg(id)
    message.success('已删除')
    await loadData()
  } catch (e: unknown) {
    message.error((e as Error)?.message || '删除失败')
  }
}

onMounted(async () => {
  await loadCategories()
  await loadData()
})
</script>

<style scoped>
.name-cell { display: inline-flex; align-items: center; gap: 6px; }
.org-icon { color: var(--app-primary, #2563eb); }
.serial-no {
  display: inline-block;
  white-space: nowrap;
  font-variant-numeric: tabular-nums;
}
.danger { color: #ff4d4f; }
.action-icon {
  display: inline-flex;
  align-items: center;
  font-size: 15px;
}
</style>
