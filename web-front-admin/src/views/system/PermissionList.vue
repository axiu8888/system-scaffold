<template>
  <div class="page">
    <div class="toolbar">
      <div class="toolbar-left">
        <a-form :model="query" layout="inline">
          <a-form-item>
            <a-input v-model:value="query.name" placeholder="菜单/权限名称" allow-clear style="width: 220px" />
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
          <a-popconfirm
            v-if="publicState.canToggle"
            :title="publicState.enabled ? '确认关闭 public 数据源？' : '确认开启 public 数据源？'"
            @confirm="onTogglePublic"
          >
            <a-button>public 数据源：{{ publicState.enabled ? '开启' : '关闭' }}</a-button>
          </a-popconfirm>
          <a-button @click="expandAll">展开全部</a-button>
          <a-button @click="collapseAll">收起全部</a-button>
          <a-button type="primary" @click="openModal()">新增菜单</a-button>
        </a-space>
      </div>
    </div>

    <a-table
      row-key="id"
      size="middle"
      :loading="loading"
      :columns="columns"
      :data-source="filteredTree"
      :pagination="false"
      :scroll="{ x: 1600, y: scrollY }"
      :expand-icon-column-index="0"
      v-model:expandedRowKeys="expandedRowKeys"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'index'">
          <span class="serial-no">{{ serialMap.get(record.id!) ?? '' }}</span>
        </template>
        <template v-else-if="column.key === 'name'">
          <span class="name-cell">
            <img
              v-if="!isButtonType(record.menuType) && isImageIcon(record.icon)"
              :src="resolveIconSrc(record.icon)"
              class="row-icon-img"
              alt=""
            />
            <component
              :is="resolveIcon(record.icon)"
              v-else-if="!isButtonType(record.menuType)"
              class="row-icon"
            />
            {{ record.name }}
          </span>
        </template>
        <template v-else-if="column.key === 'menuType'">
          {{ menuTypeLabel(record.menuType) }}
        </template>
        <template v-else-if="column.key === 'openMode'">
          {{ openModeLabel(detectOpenMode(record)) }}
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
            <a v-if="!isButtonType(record.menuType)" @click="openModal(record, true)">加子级</a>
            <a @click="openModal(record)">编辑</a>
            <a-popconfirm title="确认删除？" @confirm="handleDelete(record.id)">
              <a class="danger">删除</a>
            </a-popconfirm>
          </a-space>
        </template>
      </template>
    </a-table>

    <a-modal
      v-model:open="visible"
      :title="form.id ? '编辑菜单/权限' : '新增菜单/权限'"
      :confirm-loading="saving"
      :width="isLogicType(form.menuType) ? 1200 : 1000"
      destroy-on-close
      @ok="handleSave"
    >
      <a-form layout="horizontal" :model="form" class="modal-form" :label-col="{ flex: '88px' }" :wrapper-col="{ flex: 'auto' }">
        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="名称" name="name" required>
              <a-input v-model:value="form.name" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="上级" name="parentId">
              <a-tree-select
                v-model:value="form.parentId"
                allow-clear
                tree-default-expand-all
                placeholder="空为顶级"
                :tree-data="treeSelectData"
                :field-names="{ label: 'name', value: 'id', children: 'children' }"
              />
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="类型" name="menuType" required>
              <a-radio-group v-model:value="form.menuType" @change="onMenuTypeChange">
                <a-radio v-for="opt in menuTypeOptions" :key="opt.value" :value="opt.value">
                  {{ opt.label }}
                </a-radio>
              </a-radio-group>
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="归属端" name="targetApp">
              <a-select v-model:value="form.targetApp" :options="targetAppOptions" placeholder="选择归属端" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="排序" name="sortNo">
              <a-input-number v-model:value="form.sortNo" style="width: 100%" :min="0" :step="0.1" />
            </a-form-item>
          </a-col>

          <template v-if="!isButtonType(form.menuType)">
            <a-col :span="24">
              <div class="modal-section">页面配置</div>
            </a-col>
            <a-col :span="24">
              <a-form-item label="打开方式" required>
                <a-radio-group v-model:value="openMode" @change="onOpenModeChange">
                  <a-radio value="internal">内部页面</a-radio>
                  <a-radio value="external">外链跳转</a-radio>
                  <a-radio value="iframe">内嵌页面</a-radio>
                </a-radio-group>
              </a-form-item>
            </a-col>

            <a-col v-if="isLogicType(form.menuType)" :span="24">
              <a-form-item label="路径/链接" required>
                <a-input v-model:value="logicPath" addon-before="/logic/" placeholder="如 deviceManager" />
                <span class="form-tip">逻辑菜单的访问路径为 /logic/ + 这里填写的后缀，也是菜单编码</span>
              </a-form-item>
            </a-col>
            <a-col v-if="openMode === 'internal' && !isLogicType(form.menuType)" :span="12">
              <a-form-item label="路由 path" name="url" required>
                <a-input v-model:value="form.url" placeholder="如 /system/user" />
              </a-form-item>
            </a-col>
            <a-col v-if="openMode === 'internal' && !isLogicType(form.menuType)" :span="12">
              <a-form-item label="前端页面" required>
                <a-select
                  v-model:value="form.component"
                  show-search
                  allow-clear
                  placeholder="选择页面组件"
                  :options="componentOptions"
                  option-filter-prop="label"
                />
              </a-form-item>
            </a-col>

            <a-col v-if="openMode === 'external'" :span="24">
              <a-form-item label="外链地址" required>
                <a-input v-model:value="form.url" placeholder="如 https://qq.com" />
              </a-form-item>
            </a-col>

            <a-col v-if="openMode === 'iframe'" :span="24">
              <a-form-item label="嵌套地址" required>
                <a-input v-model:value="form.url" placeholder="如 https://example.com" />
              </a-form-item>
              <a-alert
                type="info"
                show-icon
                style="margin-bottom: 4px"
                message="部分网站禁止被嵌入（X-Frame-Options），可能显示空白。"
              />
            </a-col>

            <a-col :span="12">
              <a-form-item label="图标" name="icon">
                <IconPicker v-model="form.icon" />
              </a-form-item>
            </a-col>
            <a-col :span="6">
              <a-form-item label="是否路由" name="isRoute">
                <a-switch v-model:checked="form.isRoute" :disabled="openMode === 'external'" />
              </a-form-item>
            </a-col>
            <a-col :span="6">
              <a-form-item label="隐藏菜单" name="hidden">
                <a-switch v-model:checked="form.hidden" />
              </a-form-item>
            </a-col>
            <a-col :span="24">
              <a-form-item label="隐藏父级">
                <a-switch v-model:checked="autoHideOnlyChild" />
                <span class="form-tip">单子菜单时隐藏父级：开启后本菜单仅剩一个子菜单时，自动隐藏本菜单并把子项上提</span>
              </a-form-item>
            </a-col>
          </template>

          <a-col v-if="isButtonType(form.menuType)" :span="24">
            <a-form-item label="权限编码" name="perms">
              <a-input v-model:value="form.perms" placeholder="如 sys:user:add" />
            </a-form-item>
          </a-col>
          <a-col v-if="isTabType(form.menuType)" :span="24">
            <a-form-item label="路径/链接" name="url">
              <a-input v-model:value="form.url" placeholder="如 /system/database?tab=tables" />
              <span class="form-tip">复制此地址可直达该 Tab：填写父页面路径 + ?tab=页签key</span>
            </a-form-item>
          </a-col>
        </a-row>
      </a-form>

      <!-- 逻辑菜单：数据配置（数据源 / 显示列 / 搜索 / 关联） -->
      <LogicDataConfig v-if="isLogicType(form.menuType)" ref="logicCfgRef" :menuId="logicEditMenuId" :code="logicPath" />
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { computed, h, onMounted, reactive, ref } from 'vue'
import { useAutoQuery } from '@/utils/useAutoQuery'
import { useTableScrollY } from '@/utils/useTableScrollY'
import LogicDataConfig from '@/components/LogicDataConfig.vue'
import { saveLogicConfigByMenuId, getPublicSource, togglePublicSource } from '@/api/logicMenu'
import type { TableColumnsType } from 'ant-design-vue'
import { message, Tooltip } from 'ant-design-vue'
import { MinusSquareOutlined, PlusSquareOutlined } from '@ant-design/icons-vue'
import { createPermission, deletePermission, listPermissionTree, updatePermission } from '@/api/permission'
import { fetchDictOptions } from '@/api/dict'
import IconPicker from '@/components/IconPicker.vue'
import { isImageIcon, resolveIcon, resolveIconSrc } from '@/utils/icons'
import {
  detectOpenMode,
  IFRAME_COMPONENT,
  isHttpUrl,
  type MenuOpenMode,
} from '@/utils/menu-open'

/** 字典 menu_type：button=按钮，tab=页面内 Tab；两者都是「权限点」类型 */
const MENU_TYPE_CATALOG = 'catalog'
const MENU_TYPE_BUTTON = 'button'
const MENU_TYPE_TAB = 'tab'
const MENU_TYPE_LOGIC = 'logic'
const MENU_TYPE_TABGROUP = 'tabgroup'

interface PermRow {
  id?: string
  parentId?: string
  name?: string
  url?: string
  component?: string
  perms?: string
  icon?: string
  sortNo?: number
  menuType?: string
  targetApp?: string
  isRoute?: boolean
  hidden?: boolean
  alwaysShow?: boolean
  internalOrExternal?: boolean
  children?: PermRow[]
}

const viewModules = import.meta.glob('@/views/**/*.vue')

const { scrollY } = useTableScrollY()
const loading = ref(false)
const saving = ref(false)
const visible = ref(false)
const rawTree = ref<PermRow[]>([])
const expandedRowKeys = ref<string[]>([])
const openMode = ref<MenuOpenMode>('internal')
const menuTypeOptions = ref<{ label: string; value: string }[]>([])
/** menu_type 字典的默认项（字典启用「默认项」时才有值） */
const menuTypeDefault = ref<string | undefined>()
const targetAppOptions = [
  { value: 'all', label: '通用（所有端）' },
  { value: 'web', label: '前台 web' },
  { value: 'web_admin', label: '后台 web_admin' },
  { value: 'mobile', label: '手机端 mobile' },
]
const targetAppLabel: Record<string, string> = {
  all: '通用',
  web: '前台',
  web_admin: '后台',
  mobile: '手机端',
}
const query = reactive({ name: '' })
const form = reactive<PermRow>({
  menuType: 'menu',
  targetApp: 'all',
  isRoute: true,
  hidden: false,
  alwaysShow: true,
  sortNo: 1,
  internalOrExternal: false,
})

// 逻辑菜单路径后缀：与 form.url 的 /logic/ 前缀互转，作为菜单编码 code 的真相源
const LOGIC_PREFIX = '/logic/'
const logicPath = computed<string>({
  get: () => (form.url || '').startsWith(LOGIC_PREFIX) ? form.url!.slice(LOGIC_PREFIX.length) : (form.url || ''),
  set: (v: string) => { form.url = v ? LOGIC_PREFIX + v : '' },
})

// 表单开关语义：「单子菜单时隐藏父级」= alwaysShow 取反
// 后端 alwaysShow 默认 true（始终显示父级），null 也归一为 true
const autoHideOnlyChild = computed<boolean>({
  get: () => form.alwaysShow === false,
  set: (v: boolean) => {
    form.alwaysShow = !v
  },
})

const componentOptions = computed(() => {
  const layouts = [
    { value: 'RouteView', label: '路由容器 (RouteView) — 仅作父级目录' },
    { value: 'BasicLayout', label: '基础布局 (BasicLayout)' },
  ]
  const pages = Object.keys(viewModules)
    .map((key) => {
      const match = key.match(/views\/(.+)\.vue$/i)
      if (!match) return null
      const value = match[1].replace(/\/index$/i, '')
      if (value.startsWith('login/') || value === 'login/Login') return null
      if (value.startsWith('exception/')) return null
      return { value, label: value }
    })
    .filter(Boolean) as Array<{ value: string; label: string }>
  pages.sort((a, b) => a.label.localeCompare(b.label))
  return [...layouts, ...pages]
})

const columns: TableColumnsType = [
  { title: '序号', key: 'index', width: 140, align: 'left' },
  { title: '名称', dataIndex: 'name', key: 'name', width: 220 },
  { title: '类型', dataIndex: 'menuType', key: 'menuType', width: 100 },
  {
    title: '归属端',
    dataIndex: 'targetApp',
    key: 'targetApp',
    width: 100,
    customRender: ({ text }) => targetAppLabel[String(text)] || String(text || '通用'),
  },
  { title: '打开方式', key: 'openMode', width: 100 },
  { title: '路径/链接', dataIndex: 'url', key: 'url', width: 200, ellipsis: true },
  { title: '组件', dataIndex: 'component', key: 'component', width: 160, ellipsis: true },
  {
    title: '权限码',
    dataIndex: 'perms',
    key: 'perms',
    width: 220,
    ellipsis: true,
    customRender: ({ text }) =>
      text
        ? h(Tooltip, { title: String(text) }, { default: () => h('span', { class: 'perms-cell' }, String(text)) })
        : '—',
  },
  { title: '排序', dataIndex: 'sortNo', key: 'sortNo', width: 80 },
  { title: '操作', key: 'action', width: 280 },
]

const filteredTree = computed(() => {
  if (!query.name) return rawTree.value
  const kw = query.name
  const filter = (nodes: PermRow[]): PermRow[] =>
    nodes
      .map((n) => {
        const children = n.children ? filter(n.children) : []
        if ((n.name || '').includes(kw) || children.length) return { ...n, children }
        return null
      })
      .filter(Boolean) as PermRow[]
  return filter(rawTree.value)
})

/** 层级序号：1 / 1.1 / 1.2 / 2 ... */
const serialMap = computed(() => {
  const map = new Map<string, string>()
  const walk = (nodes: PermRow[], prefix = '') => {
    nodes.forEach((n, i) => {
      const no = prefix ? `${prefix}.${i + 1}` : `${i + 1}`
      if (n.id) map.set(n.id, no)
      if (n.children?.length) walk(n.children, no)
    })
  }
  walk(filteredTree.value)
  return map
})

const treeSelectData = computed(() => {
  const walk = (nodes: PermRow[]): PermRow[] =>
    nodes
      .filter((n) => !isButtonType(n.menuType))
      .map((n) => ({
        ...n,
        disabled: n.id === form.id,
        children: n.children ? walk(n.children) : undefined,
      }))
  return walk(rawTree.value)
})

function isButtonType(t?: string) {
  return t === MENU_TYPE_BUTTON || t === MENU_TYPE_TAB
}

function isTabType(t?: string) {
  return t === MENU_TYPE_TAB
}

function isLogicType(t?: string) {
  return t === MENU_TYPE_LOGIC
}

function isTabGroupType(t?: string) {
  return t === MENU_TYPE_TABGROUP
}

const logicCfgRef = ref<InstanceType<typeof LogicDataConfig> | null>(null)
/** 编辑逻辑菜单时传入的菜单 ID；组件挂载后据此自行加载配置 */
const logicEditMenuId = ref<string | undefined>(undefined)

function menuTypeLabel(t?: string) {
  const hit = menuTypeOptions.value.find((o) => o.value === t)
  return hit?.label || t || '-'
}

function openModeLabel(mode: MenuOpenMode) {
  return ({ internal: '内部页面', external: '外链跳转', iframe: '内嵌页面' } as Record<MenuOpenMode, string>)[mode]
}

function onMenuTypeChange() {
  if (isTabGroupType(form.menuType)) {
    // Tab 容器：组件固定，路径由用户填（作为父路由），可挂多个子菜单作为 Tab
    openMode.value = 'internal'
    form.component = 'system/TabGroupView'
    form.internalOrExternal = false
    form.isRoute = true
    return
  }
  if (isLogicType(form.menuType)) {
    // 逻辑菜单：组件固定，url/perms 由编码在保存时生成
    openMode.value = 'internal'
    form.component = 'logic/LogicDataView'
    form.internalOrExternal = false
    form.isRoute = true
    return
  }
  if (isButtonType(form.menuType)) {
    openMode.value = 'internal'
    form.component = ''
    // Tab 保留 url（用于「复制路径直达该 Tab」），Button 不需要 url
    if (!isTabType(form.menuType)) form.url = ''
    form.internalOrExternal = false
  } else if (!form.component && openMode.value === 'internal') {
    form.component = form.menuType === MENU_TYPE_CATALOG ? 'RouteView' : undefined
  }
}

function onOpenModeChange() {
  applyOpenModeDefaults(true)
}

function applyOpenModeDefaults(clearUrl: boolean) {
  if (openMode.value === 'external') {
    form.component = ''
    form.internalOrExternal = true
    form.isRoute = false
    if (clearUrl && !isHttpUrl(form.url)) form.url = 'https://'
  } else if (openMode.value === 'iframe') {
    form.component = IFRAME_COMPONENT
    form.internalOrExternal = false
    form.isRoute = true
    if (clearUrl && !isHttpUrl(form.url)) form.url = 'https://'
  } else {
    form.internalOrExternal = false
    form.isRoute = true
    if (clearUrl && isHttpUrl(form.url)) form.url = ''
    if (!form.component || form.component === IFRAME_COMPONENT) {
      form.component = form.menuType === MENU_TYPE_CATALOG ? 'RouteView' : undefined
    }
  }
}

/** 默认只展开第一层：顶层中有子项的节点 */
function collectFirstLevelIds(nodes: PermRow[]): string[] {
  return nodes.filter((n) => n.children?.length && n.id).map((n) => n.id!)
}

function collectExpandableIds(nodes: PermRow[]): string[] {
  const ids: string[] = []
  const walk = (list: PermRow[]) => {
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
  expandedRowKeys.value = collectExpandableIds(filteredTree.value)
}

function collapseAll() {
  expandedRowKeys.value = []
}

function expandChildren(record: PermRow) {
  const ids = collectExpandableIds([record])
  if (!ids.length) return
  expandedRowKeys.value = Array.from(new Set([...expandedRowKeys.value, ...ids]))
}

function collapseChildren(record: PermRow) {
  const ids = new Set(collectExpandableIds([record]))
  if (!ids.size) return
  expandedRowKeys.value = expandedRowKeys.value.filter((id) => !ids.has(id))
}

// 内置必备类型：无论数据库字典是否配置，这些类型都必须可选（尤其 logic 逻辑菜单）
const BUILTIN_MENU_TYPES = [
  { label: '一级菜单', value: 'catalog' },
  { label: '子菜单', value: 'menu' },
  { label: '按钮', value: 'button' },
  { label: 'Tab', value: 'tab' },
  { label: '分组', value: 'group' },
  { label: '逻辑菜单', value: 'logic' },
  { label: 'Tab容器', value: 'tabgroup' },
]

async function loadMenuTypes() {
  let fromDict: Array<{ label: string; value: string }> = []
  try {
    const { options, defaultValue } = await fetchDictOptions('menu_type', false)
    fromDict = options.map((o) => ({ label: o.label, value: String(o.value) }))
    // 字典开了「默认项」就用它预填菜单类型
    menuTypeDefault.value = defaultValue as string | undefined
  } catch {
    // 字典读取失败时仍用内置类型
  }
  // 合并：内置类型必备（字典有同名则用字典 label），字典里的其它自定义类型追加
  const merged = BUILTIN_MENU_TYPES.map((b) => {
    const hit = fromDict.find((d) => d.value === b.value)
    return hit ? { ...b, label: hit.label } : { ...b }
  })
  for (const d of fromDict) {
    if (!merged.some((m) => m.value === d.value)) merged.push(d)
  }
  menuTypeOptions.value = merged
}

async function loadData() {
  loading.value = true
  try {
    const { data } = await listPermissionTree()
    rawTree.value = ((data.result ?? data.data) as PermRow[]) || []
    // 默认展开第一层，方便一眼看到主要菜单结构
    expandedRowKeys.value = collectFirstLevelIds(rawTree.value)
  } catch (e: unknown) {
    message.error((e as Error)?.message || '加载失败')
  } finally {
    loading.value = false
  }
}

// 权限树为一次性拉取，名称过滤由 computed filteredTree 实时完成；
// 这里仅在条件变化时自动展开命中的分支，避免用户还要手动点「展开全部」。
useAutoQuery(query, () => {
  expandedRowKeys.value = collectExpandableIds(filteredTree.value)
})
function resetQuery() {
  query.name = ''
  expandedRowKeys.value = []
}

function openModal(record?: PermRow, asChild = false) {
  Object.assign(form, {
    id: undefined,
    parentId: undefined,
    name: '',
    url: '',
    component: 'RouteView',
    perms: '',
    icon: '',
    sortNo: 1,
    // 字典开了「默认项」就用它预填菜单类型
    menuType: menuTypeDefault.value || 'menu',
    targetApp: 'all',
    isRoute: true,
    hidden: false,
    alwaysShow: true,
    internalOrExternal: false,
  })
  if (isButtonType(form.menuType)) {
    form.component = ''
  }
  openMode.value = 'internal'
  if (record && asChild) {
    form.parentId = record.id
    form.menuType = record.menuType === MENU_TYPE_CATALOG ? 'menu' : MENU_TYPE_BUTTON
    form.component = isButtonType(form.menuType) ? '' : undefined
  } else if (record) {
    Object.assign(form, {
      id: record.id,
      parentId: record.parentId || undefined,
      name: record.name,
      url: record.url,
      component: record.component,
      perms: record.perms,
      icon: record.icon,
      sortNo: Number(record.sortNo ?? 1),
      menuType: record.menuType || 'menu',
      targetApp: record.targetApp || 'all',
      isRoute: record.isRoute !== false,
      hidden: !!record.hidden,
      alwaysShow: record.alwaysShow !== false,
      internalOrExternal: !!record.internalOrExternal,
    })
    openMode.value = detectOpenMode(record)
    applyOpenModeDefaults(false)
  }
  // 逻辑菜单：把菜单 ID 传给子组件，由它在挂载时自行加载配置
  logicEditMenuId.value = isLogicType(form.menuType) ? record?.id : undefined
  visible.value = true
}

async function handleSave() {
  if (!form.name?.trim()) {
    message.warning('请填写名称')
    return
  }
  if (!isButtonType(form.menuType) && !isLogicType(form.menuType)) {
    if (openMode.value === 'internal') {
      if (!form.url?.trim()) {
        message.warning('请填写路由 path')
        return
      }
      if (!form.component) {
        message.warning('请选择前端页面')
        return
      }
    } else {
      if (!isHttpUrl(form.url)) {
        message.warning('请填写完整的 http(s) 地址')
        return
      }
    }
  }

  // 按打开方式写回字段
  if (isButtonType(form.menuType)) {
    form.component = ''
    form.url = form.url || ''
    form.internalOrExternal = false
  } else if (openMode.value === 'external') {
    form.component = ''
    form.internalOrExternal = true
    form.isRoute = false
  } else if (openMode.value === 'iframe') {
    form.component = IFRAME_COMPONENT
    form.internalOrExternal = false
    form.isRoute = true
  } else {
    form.internalOrExternal = false
  }

  // 逻辑菜单：从数据配置组件取编码，生成 url / perms / component
  let logicData: ReturnType<NonNullable<typeof logicCfgRef.value>['getData']> = null
  if (isLogicType(form.menuType)) {
    const code = logicPath.value.trim()
    if (!code) { message.warning('请填写逻辑菜单的路径后缀'); return }
    logicData = logicCfgRef.value?.getData() || null
    if (!logicData) return
    // 路径后缀即菜单编码，统一回写，避免与配置向导里的旧值不一致
    logicData.code = code
    form.component = 'logic/LogicDataView'
    form.url = `${LOGIC_PREFIX}${code}`
    form.perms = `sys:logic:${code}`
    form.internalOrExternal = false
    form.isRoute = true
  }

  saving.value = true
  try {
    const payload = {
      ...form,
      parentId: form.parentId || '',
      sortNo: form.sortNo ?? 1,
    }
    let menuId = form.id
    if (form.id) {
      await updatePermission(payload)
    } else {
      const { data } = await createPermission(payload)
      menuId = (data.result ?? data.data) as string | undefined
    }
    // 逻辑菜单：联动保存数据配置
    if (isLogicType(form.menuType) && logicData && menuId) {
      await saveLogicConfigByMenuId({
        menu: { menuId, code: logicData.code, pkColumn: logicData.pkColumn,
                tableSchema: logicData.tableSchema, tableName: logicData.tableName },
        columns: logicData.columns, queries: logicData.queries,
      })
    }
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
  await deletePermission(id)
  message.success('已删除')
  await loadData()
}

// ---- public 数据源开关（超管） ----
const publicState = reactive({ enabled: false, canToggle: false })
async function loadPublicState() {
  const { data } = await getPublicSource()
  const res = data.result ?? data.data
  if (res) { publicState.enabled = !!res.enabled; publicState.canToggle = !!res.canToggle }
}
async function onTogglePublic() {
  const { data } = await togglePublicSource(!publicState.enabled)
  if (data.success) { message.success('已切换'); loadPublicState() }
}

onMounted(async () => {
  await loadMenuTypes()
  await loadData()
  await loadPublicState()
})
</script>

<style scoped>
.toolbar {
  margin-bottom: 0;
}
.danger { color: #ff4d4f; }
.action-icon {
  display: inline-flex;
  align-items: center;
  font-size: 15px;
}
.serial-no {
  display: inline-block;
  white-space: nowrap;
  font-variant-numeric: tabular-nums;
}
.perms-cell {
  display: inline-block;
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  vertical-align: bottom;
  font-family: 'SFMono-Regular', Consolas, monospace;
  font-size: 12px;
  color: var(--app-muted);
}
.name-cell {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  white-space: nowrap;
}
.row-icon {
  color: #1677ff;
  font-size: 15px;
}
.row-icon-img {
  width: 16px;
  height: 16px;
  object-fit: contain;
}
.form-tip {
  display: block;
  margin-top: 4px;
  color: #8c8c8c;
  font-size: 12px;
  line-height: 1.5;
}
</style>
