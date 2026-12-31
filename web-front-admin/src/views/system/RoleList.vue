<template>
  <div class="page">
    <div class="toolbar">
      <div class="toolbar-left">
        <a-form :model="query" layout="inline">
          <a-form-item>
            <a-input v-model:value="query.roleName" placeholder="角色名称" allow-clear style="width: 200px" />
          </a-form-item>
          <a-form-item>
            <a-space>
              <a-button @click="resetQuery">重置</a-button>
            </a-space>
          </a-form-item>
        </a-form>
      </div>
      <div class="toolbar-right">
        <a-button type="primary" @click="openModal()">新增角色</a-button>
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
        <template v-else-if="column.key === 'createTime'">
          {{ formatDateTime(record.createTime) || '-' }}
        </template>
        <template v-else-if="column.key === 'action'">
          <a-space>
            <a @click="openModal(record)">编辑</a>
            <a @click="openAuth(record)">菜单授权</a>
            <a-popconfirm title="确认删除该角色？" @confirm="handleDelete(record.id)">
              <a class="danger">删除</a>
            </a-popconfirm>
          </a-space>
        </template>
      </template>
    </a-table>

    <a-modal v-model:open="visible" :title="form.id ? '编辑角色' : '新增角色'" :confirm-loading="saving" width="720px" destroy-on-close @ok="handleSave">
      <a-form layout="horizontal" :model="form" class="modal-form" :label-col="{ flex: '88px' }" :wrapper-col="{ flex: 'auto' }">
        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="角色名称" name="roleName" required>
              <a-input v-model:value="form.roleName" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="角色编码" name="roleCode" required>
              <a-input v-model:value="form.roleCode" :disabled="!!form.id" />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="描述" name="description">
              <a-textarea v-model:value="form.description" :rows="5" />
            </a-form-item>
          </a-col>
        </a-row>
      </a-form>
    </a-modal>

    <a-drawer v-model:open="authVisible" title="菜单授权" width="520" :destroy-on-close="true">
      <a-spin :spinning="authLoading">
        <div class="auth-tip">可勾选菜单与按钮权限；按钮节点会显示权限码。</div>
        <a-tree
          v-model:checkedKeys="checkedKeys"
          checkable
          default-expand-all
          :tree-data="permTree"
          :field-names="{ title: 'title', key: 'id', children: 'children' }"
        />
      </a-spin>
      <template #footer>
        <a-space>
          <a-button @click="authVisible = false">取消</a-button>
          <a-button type="primary" :loading="saving" @click="saveAuth">保存</a-button>
        </a-space>
      </template>
    </a-drawer>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useAutoQuery } from '@/utils/useAutoQuery'
import { useTableScrollY } from '@/utils/useTableScrollY'
import { formatDateTime } from '@/utils/date'
import type { TableColumnsType, TablePaginationConfig } from 'ant-design-vue'
import { message } from 'ant-design-vue'
import { createRole, deleteRole, listRoles, updateRole } from '@/api/role'
import { listPermissionTree } from '@/api/permission'
import request from '@/utils/request'

interface RoleRow {
  id?: string
  roleName?: string
  roleCode?: string
  description?: string
  createTime?: string
}

const { scrollY } = useTableScrollY()
const loading = ref(false)
const saving = ref(false)
const visible = ref(false)
const authVisible = ref(false)
const authLoading = ref(false)
const dataSource = ref<RoleRow[]>([])
const permTree = ref<AuthTreeNode[]>([])
const checkedKeys = ref<string[]>([])
const lastPermissionIds = ref('')
const currentRoleId = ref('')

const query = reactive({ roleName: '' })
const form = reactive<RoleRow>({})
const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showTotal: (t: number) => `共 ${t} 条`,
})

const columns: TableColumnsType = [
  { title: '序号', key: 'index', width: 64, align: 'center' },
  { title: '角色名称', dataIndex: 'roleName', key: 'roleName', width: 260 },
  { title: '角色编码', dataIndex: 'roleCode', key: 'roleCode', width: 260 },
  { title: '描述', dataIndex: 'description', key: 'description' },
  { title: '创建时间', dataIndex: 'createTime', key: 'createTime', width: 170 },
  { title: '操作', key: 'action', width: 220, align: 'center' },
]

interface AuthTreeNode {
  id?: string
  name?: string
  perms?: string
  menuType?: string
  isLeaf?: boolean
  children?: AuthTreeNode[]
  title?: string
  [key: string]: unknown
}

/** Tree 会尊重 isLeaf；种子数据里菜单常标成叶子，导致按钮子节点不显示 */
function normalizeAuthTree(nodes: AuthTreeNode[]): AuthTreeNode[] {
  return nodes.map((n) => {
    const children = n.children?.length ? normalizeAuthTree(n.children) : undefined
    const isButton = n.menuType === 'button' || n.menuType === 'tab'
    const title =
      isButton && n.perms ? `${n.name || ''}（${n.perms}）` : n.name || ''
    return {
      ...n,
      title,
      isLeaf: !children?.length,
      children,
    }
  })
}

async function loadData() {
  loading.value = true
  try {
    const { data } = await listRoles({
      pageNo: pagination.current,
      pageSize: pagination.pageSize,
      roleName: query.roleName || undefined,
    })
    const result = (data.result ?? data.data) as { records?: RoleRow[]; total?: number }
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
// 查询条件双向绑定，输入后自动查询（防抖 300ms）
const triggerSearch = useAutoQuery(query, handleSearch)
function resetQuery() {
  query.roleName = ''
  triggerSearch()
}
function onTableChange(pag: TablePaginationConfig) {
  pagination.current = pag.current || 1
  pagination.pageSize = pag.pageSize || 10
  loadData()
}

function openModal(record?: RoleRow) {
  Object.assign(form, { id: undefined, roleName: '', roleCode: '', description: '' }, record || {})
  visible.value = true
}

async function handleSave() {
  if (!form.roleName?.trim() || !form.roleCode?.trim()) {
    message.warning('请填写角色名称和编码')
    return
  }
  saving.value = true
  try {
    if (form.id) await updateRole({ ...form })
    else await createRole({ ...form, scopeType: 0 })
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
  await deleteRole(id)
  message.success('已删除')
  await loadData()
}

async function openAuth(record: RoleRow) {
  currentRoleId.value = record.id || ''
  authVisible.value = true
  authLoading.value = true
  try {
    const [treeRes, checkedRes] = await Promise.all([
      listPermissionTree(),
      request.get('/sys/permission/queryRolePermission', { params: { roleId: record.id } }),
    ])
    const raw = ((treeRes.data.result ?? treeRes.data.data) as AuthTreeNode[]) || []
    permTree.value = normalizeAuthTree(raw)
    const ids = ((checkedRes.data.result ?? checkedRes.data.data) as string[]) || []
    checkedKeys.value = ids
    lastPermissionIds.value = ids.join(',')
  } finally {
    authLoading.value = false
  }
}

async function saveAuth() {
  saving.value = true
  try {
    const keys = Array.isArray(checkedKeys.value)
      ? checkedKeys.value
      : ((checkedKeys.value as { checked?: string[] })?.checked || [])
    await request.post('/sys/permission/saveRolePermission', {
      roleId: currentRoleId.value,
      permissionIds: keys.join(','),
      lastPermissionIds: lastPermissionIds.value,
    })
    message.success('授权成功')
    authVisible.value = false
  } catch (e: unknown) {
    message.error((e as Error)?.message || '授权失败')
  } finally {
    saving.value = false
  }
}

onMounted(loadData)
</script>

<style scoped>
.danger { color: #ff4d4f; }
.auth-tip {
  margin-bottom: 12px;
  color: rgba(0, 0, 0, 0.45);
  font-size: 13px;
}
</style>
