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
            <a v-if="canHaveChildren(record.menuType)" @click="openModal(record, true)">加子级</a>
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
                <a-radio v-for="opt in effectiveMenuTypeOptions" :key="opt.value" :value="opt.value">
                  {{ opt.label }}
                </a-radio>
              </a-radio-group>
              <div v-if="selectedTypeDoc" class="type-doc">
                <span class="type-doc-tag">类型说明</span>
                {{ selectedTypeDoc }}
              </div>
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

          <!-- 页面类配置：仅「有页面」的类型（目录/普通菜单/逻辑菜单/Tab容器）显示 -->
          <template v-if="isPageType">
            <a-col :span="24">
              <div class="modal-section">页面配置</div>
            </a-col>

            <!-- 打开方式：只有普通菜单需要选，其它类型固定为内部页面 -->
            <a-col v-if="needOpenMode" :span="24">
              <a-form-item label="打开方式" required>
                <a-radio-group v-model:value="openMode" @change="onOpenModeChange">
                  <a-radio value="internal">内部页面</a-radio>
                  <a-radio value="external">外链跳转</a-radio>
                  <a-radio value="iframe">内嵌页面</a-radio>
                </a-radio-group>
              </a-form-item>
            </a-col>

            <!-- 逻辑菜单：路径后缀即菜单编码 -->
            <a-col v-if="isLogicType(form.menuType)" :span="24">
              <a-form-item label="路径/链接" required>
                <a-input v-model:value="logicPath" addon-before="/logic/" placeholder="如 deviceManager" />
                <span class="form-tip">逻辑菜单的访问路径为 /logic/ + 这里填写的后缀，也是菜单编码</span>
              </a-form-item>
            </a-col>

            <!-- 路由 path：目录 / 普通菜单(内部) 填完整路径；Tab容器只填可读编码 -->
            <a-col v-if="needRoutePath" :span="needComponent ? 12 : 24">
              <a-form-item :label="isTabGroupType(form.menuType) ? '容器编码' : '路由 path'" name="url" required>
                <a-input v-model:value="form.url" :placeholder="isTabGroupType(form.menuType) ? '如 patient' : '如 /system/user'" />
                <span v-if="isTabGroupType(form.menuType)" class="form-tip">
                  填一个英文标识即可，访问路径为 <code>/tab-group/编码</code>（如 <code>patient</code> → <code>/tab-group/patient</code>）；其下子菜单显示成页面顶部页签
                </span>
              </a-form-item>
            </a-col>
            <!-- 前端页面：普通菜单 + 内部页面 -->
            <a-col v-if="needComponent" :span="12">
              <a-form-item label="前端页面" required>
                <a-select
                  v-model:value="form.component"
                  show-search
                  allow-clear
                  placeholder="选择页面组件（可输入关键词搜索，如“用户”“字典”）"
                  :options="componentOptions"
                  option-filter-prop="label"
                />
                <div v-if="selectedComponentDoc" class="component-doc">
                  <span class="component-doc-tag">组件说明</span>
                  {{ selectedComponentDoc.detail }}
                </div>
              </a-form-item>
            </a-col>

            <!-- 外链 / 内嵌：仅普通菜单 -->
            <a-col v-if="form.menuType === 'menu' && openMode === 'external'" :span="24">
              <a-form-item label="外链地址" required>
                <a-input v-model:value="form.url" placeholder="如 https://qq.com" />
              </a-form-item>
            </a-col>
            <a-col v-if="form.menuType === 'menu' && openMode === 'iframe'" :span="24">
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

          <!-- 权限点配置：按钮 / 页面内Tab（历史） -->
          <a-col v-if="needPerms" :span="24">
            <a-form-item label="权限编码" name="perms" required>
              <a-input v-model:value="form.perms" placeholder="如 sys:user:add" />
            </a-form-item>
          </a-col>
          <a-col v-if="isTabType(form.menuType)" :span="24">
            <a-form-item label="直达路径" name="url">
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

/** 各类型的一句话说明：选中类型后展示，帮助管理员选对类型 */
const MENU_TYPE_DOCS: Record<string, string> = {
  catalog: '一级目录：侧边栏分组，可挂多个子菜单，自身不显示内容。',
  menu: '普通菜单：对应一个独立页面，可设为内部页面 / 外链 / 内嵌窗口。',
  button: '按钮权限：控制页面上某个按钮或操作的显隐，不产生页面。',
  tab: '页面内 Tab（历史类型）：用权限码控制静态页面里的某个页签；新菜单请改用「Tab容器」。',
  group: '分组：兼容历史数据，作用同目录。',
  logic: '逻辑菜单：配置数据表后自动生成增删改查页面，无需写前端代码。',
  tabgroup: 'Tab容器：把下面的子菜单显示成页面顶部的一个个页签（如患者管理的住院 / 出院 / 门诊）。',
}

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

/**
 * 前端页面组件说明：key 为组件路径（与 options 的 value 一致）。
 * 作用：菜单管理选「前端页面」时告诉管理员每个组件是干嘛的、该怎么用。
 * - short：拼进下拉 label 的一句话说明（搜索也能命中）
 * - detail：选中后展示的完整说明（功能 + 典型用法）
 * 未在此登记的组件（后续新增页面）仍能正常出现在下拉里，只是没有说明。
 */
interface ComponentDoc { short: string; detail: string }
const COMPONENT_DOCS: Record<string, ComponentDoc> = {
  RouteView: {
    short: '路由容器：只做父级目录，不显示内容',
    detail: '纯路由占位组件，本身不渲染任何页面内容。用于「一级菜单 / 目录」这类只有子菜单、自己不需要页面的节点；配置后子菜单会渲染在它的位置。一般选「一级菜单」类型时系统会自动带上。',
  },
  BasicLayout: {
    short: '基础布局：整站的侧边栏 + 顶栏框架',
    detail: '整站的外层布局框架（左侧菜单、顶部导航、内容区）。通常作为根路由使用，一般不需要给普通菜单项选它；除非你要把某个菜单作为一套全新布局的根节点。',
  },
  'system/TabGroupView': {
    short: 'Tab 容器：把多个子菜单显示成页面内多个页签',
    detail: '页面内多页签容器。选「Tab容器」类型时系统会自动锁定此组件；在它下面挂的「逻辑菜单 / 普通页面」子菜单会变成顶部一个个 Tab（如患者管理的住院/出院/门诊）。普通菜单不要选它。',
  },
  'logic/LogicDataView': {
    short: '逻辑菜单通用页：配置生成的增删改查列表',
    detail: '配置驱动的通用数据表格，无需写前端代码。选「逻辑菜单」类型时系统会自动锁定此组件，并显示数据配置向导（字段配置、查询与操作）；保存后即可得到一个完整的增删改查页面。普通菜单不要手选它。',
  },
  'system/Iframe': {
    short: '内嵌窗口：把外部网页嵌入系统内显示',
    detail: '把第三方系统页面用 iframe 嵌进本系统（如已有的报表、监控页面）。当「打开方式」选「内嵌窗口」时系统会自动使用；需要同时填写完整的 http(s) 网址。',
  },
  'system/UserList': {
    short: '用户管理：账号的增删改查与授权',
    detail: '管理系统用户：新增/编辑/删除账号、重置密码、分配角色与所属机构。',
  },
  'system/RoleList': {
    short: '角色管理：角色定义与菜单授权',
    detail: '管理系统角色：新增/编辑/删除角色，并给角色勾选可访问的菜单权限与数据规则。',
  },
  'system/OrgList': {
    short: '机构管理：医院/科室等组织机构的树形维护',
    detail: '维护组织机构树（如医院 → 科室 → 病区），支持新增、编辑、删除与排序，是数据隔离（机构权限池）的基础。',
  },
  'system/PermissionList': {
    short: '菜单权限管理：维护菜单树与按钮权限（当前页）',
    detail: '就是你现在所在的页面。维护整个菜单/权限树：新增目录、菜单、按钮、Tab容器、逻辑菜单，配置路径、组件、图标、授权范围等。',
  },
  'system/DictList': {
    short: '字典管理：下拉选项等数据字典的维护',
    detail: '维护数据字典及字典项（如性别、状态、菜单类型），支持启用/停用、指定默认项。逻辑菜单的下拉搜索、表单下拉都从这里取选项。',
  },
  'system/AuditLogList': {
    short: '审计日志：查操作日志与登录日志',
    detail: '查看系统自动记录的操作日志与登录日志（谁、何时、做了什么、IP、耗时、结果），支持查询、看详情与清理。',
  },
  'system/RecycleList': {
    short: '回收站：还原或彻底删除已删数据',
    detail: '逻辑删除的数据先进入这里，可还原（含级联关联数据）；超期数据转入归档，最终可物理删除，删除不可恢复。',
  },
  'system/JobList': {
    short: '定时任务：Quartz 任务的启停与执行日志',
    detail: '管理定时任务（Quartz）：新增/编辑任务、Cron 表达式配置、立即执行一次、启停调度、查看执行日志。',
  },
  'system/DatabaseManager': {
    short: '数据库管理：数据表与建表默认字段（Tab 容器）',
    detail: '数据库管理入口，内含「数据表」和「新建表默认字段」两个页签：在线查看表结构、建表改表删表，以及维护新建表时预置的通用字段。',
  },
  'system/TableManager': {
    short: '数据表：查看表结构、在线建表/改表',
    detail: '数据库管理里的「数据表」页：按 schema 浏览表与字段结构（含中文注释）、在线新建/修改/删除表。一般是作为 DatabaseManager 的子页使用，不直接单独挂菜单。',
  },
  'system/TableFieldDefaults': {
    short: '新建表默认字段：建表时自动带上哪些字段',
    detail: '数据库管理里的「新建表默认字段」页：维护新建表时自动预置的通用字段（如 id、create_time、del_flag）。一般作为 DatabaseManager 的子页使用。',
  },
  'file/FileManager': {
    short: '文件管理：网盘式的文件/文件夹管理',
    detail: '独立的网盘模块：上传/下载文件、建文件夹、在线预览（图片/PDF/电子书）、WebDAV 访问、按机构隔离文件空间。',
  },
}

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
/** 实际渲染的选项：编辑历史 tab 数据时临时补回 tab 选项，保证历史数据可正常编辑/回显 */
const effectiveMenuTypeOptions = computed(() => {
  const opts = menuTypeOptions.value
  if (form.menuType === MENU_TYPE_TAB && !opts.some((o) => o.value === MENU_TYPE_TAB)) {
    return [...opts, { label: '页面内Tab（历史）', value: MENU_TYPE_TAB }]
  }
  return opts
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
      const doc = COMPONENT_DOCS[value]
      // label 带上一句话说明：下拉里直接可读，且 option-filter-prop="label" 让搜索也能命中说明
      return { value, label: doc ? `${value} — ${doc.short}` : value }
    })
    .filter(Boolean) as Array<{ value: string; label: string }>
  pages.sort((a, b) => a.label.localeCompare(b.label))
  const layoutItems = layouts.map((l) => ({
    ...l,
    label: COMPONENT_DOCS[l.value] ? `${l.label} — ${COMPONENT_DOCS[l.value].short}` : l.label,
  }))
  return [...layoutItems, ...pages]
})

/** 当前选中组件的详细说明（功能 + 用法），展示在下拉框下方 */
const selectedComponentDoc = computed<ComponentDoc | null>(() => {
  // 下拉 value 始终是纯路径，但兼容历史数据里可能存在的 "路径 — 说明" 形式
  const key = String(form.component || '').split('—')[0].trim()
  return COMPONENT_DOCS[key] || null
})

/** 当前选中类型的说明（选中类型后展示在单选下方） */
const selectedTypeDoc = computed<string>(() => {
  const t = String(form.menuType || '')
  const opt = menuTypeOptions.value.find((o) => o.value === t)
  const desc = MENU_TYPE_DOCS[t]
  return desc ? `${opt?.label || t}：${desc}` : (opt?.label || '')
})

// ---- 字段显隐策略：表单跟着类型走，每种类型只显示它真正需要的字段 ----
/** 是否「有页面」的类型（非按钮/非Tab权限点）：需要图标、路径、各类开关 */
const isPageType = computed(() => !isButtonType(form.menuType))
/** 是否需要「打开方式」：只有普通菜单需要选 内部/外链/内嵌；目录、逻辑菜单、Tab容器、按钮都固定内部 */
const needOpenMode = computed(() => form.menuType === 'menu')
/** 是否需要「前端页面组件」下拉：普通菜单 + 内部页面 */
const needComponent = computed(() => form.menuType === 'menu' && openMode.value === 'internal')
/** 是否需要「普通路由 path」输入：一级目录 / 普通菜单(内部) / Tab容器 */
const needRoutePath = computed(() =>
  form.menuType === MENU_TYPE_CATALOG ||
  form.menuType === MENU_TYPE_TABGROUP ||
  (form.menuType === 'menu' && openMode.value === 'internal'),
)
/** 是否需要「权限编码」输入：按钮 / 页面内Tab */
const needPerms = computed(() => isButtonType(form.menuType))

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
  { title: '操作', key: 'action', width: 280, align: 'center' },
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

/** 哪些类型允许挂子项：目录 / 普通菜单 / 分组 / Tab容器；逻辑菜单与按钮/Tab 都是叶子 */
function canHaveChildren(t?: string) {
  return t === MENU_TYPE_CATALOG || t === 'menu' || t === 'group' || isTabGroupType(t)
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

/**
 * 切换类型时：先把「不属于新类型」的残留字段清掉，再写入该类型的固有默认值。
 * 这样从逻辑菜单切回普通菜单、或从按钮切到页面时，不会带着旧的 url / perms / component。
 */
function onMenuTypeChange() {
  // 1) 统一清掉类型相关字段，下面按新类型重新装配
  form.url = ''
  form.perms = ''
  form.component = ''
  form.internalOrExternal = false
  form.isRoute = true
  openMode.value = 'internal'

  if (isTabGroupType(form.menuType)) {
    // Tab 容器：组件固定，路径由用户填（作为父路由），子菜单即为各 Tab
    form.component = 'system/TabGroupView'
  } else if (isLogicType(form.menuType)) {
    // 逻辑菜单：组件固定，url/perms 由编码在保存时生成
    form.component = 'logic/LogicDataView'
  } else if (isButtonType(form.menuType)) {
    // 按钮 / 页面内Tab：纯权限点，无页面；Tab 的 url（直达路径）由用户自行填写
    form.isRoute = false
  } else if (form.menuType === MENU_TYPE_CATALOG) {
    // 一级目录：固定 RouteView，仅需路径与图标
    form.component = 'RouteView'
  }
  // 普通菜单（menu）：组件留空，由用户从「前端页面」下拉选择；打开方式默认 internal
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
// 注意：已移除历史类型 tab（页面内Tab）——新增统一用 Tab容器；历史 tab 数据在编辑时会自动补回选项
const BUILTIN_MENU_TYPES = [
  { label: '一级菜单', value: 'catalog' },
  { label: '子菜单', value: 'menu' },
  { label: '按钮', value: 'button' },
  { label: '分组', value: 'group' },
  { label: '逻辑菜单', value: 'logic' },
  { label: 'Tab容器', value: 'tabgroup' },
]

async function loadMenuTypes() {
  let fromDict: Array<{ label: string; value: string }> = []
  try {
    const { options, defaultValue } = await fetchDictOptions('menu_type', false)
    // 过滤掉历史 tab 类型：新增时不再出现，统一用 Tab容器
    fromDict = options
      .filter((o) => String(o.value) !== MENU_TYPE_TAB)
      .map((o) => ({ label: o.label, value: String(o.value) }))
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
  openMode.value = 'internal'
  // 新建（含字典默认类型）：走一遍联动，写入该类型的组件/开关默认值，避免带错字段
  if (!record) onMenuTypeChange()
  if (record && asChild) {
    form.parentId = record.id
    // 智能默认：按父级类型推断子项最可能是什么，减少手动改类型
    //   Tab容器 → 逻辑菜单（Tab 内容通常是配置生成的增删改查页）
    //   一级菜单/普通菜单/分组 → 普通菜单（子页面）
    //   逻辑菜单/按钮 → 按钮（给页面加权限点）
    const parent = record.menuType
    form.menuType = isTabGroupType(parent)
      ? MENU_TYPE_LOGIC
      : (parent === MENU_TYPE_CATALOG || parent === 'menu' || parent === 'group')
        ? 'menu'
        : MENU_TYPE_BUTTON
    form.component = ''
    // 复用类型联动，写入该类型的固有默认值（组件、isRoute、打开方式等）
    onMenuTypeChange()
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
  // 按钮 / 页面内Tab：权限编码必填
  if (needPerms.value && !form.perms?.trim()) {
    message.warning('请填写权限编码')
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
                tableSchema: logicData.tableSchema, tableName: logicData.tableName,
                buttons: logicData.buttons },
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
  color: var(--app-primary, #2563eb);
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
.component-doc {
  margin-top: 6px;
  padding: 8px 10px;
  background: #f6f8fb;
  border-left: 3px solid var(--app-primary, #2563eb);
  border-radius: 4px;
  color: #595959;
  font-size: 12px;
  line-height: 1.6;
}
.component-doc-tag {
  display: inline-block;
  margin-right: 6px;
  padding: 0 6px;
  background: var(--app-primary-soft, #eff6ff);
  color: var(--app-primary, #2563eb);
  border-radius: 3px;
  font-size: 11px;
  white-space: nowrap;
}
.type-doc {
  margin-top: 6px;
  padding: 8px 10px;
  background: #f6ffed;
  border-left: 3px solid #52c41a;
  border-radius: 4px;
  color: #595959;
  font-size: 12px;
  line-height: 1.6;
}
.type-doc-tag {
  display: inline-block;
  margin-right: 6px;
  padding: 0 6px;
  background: #e8f8e0;
  color: #389e0d;
  border-radius: 3px;
  font-size: 11px;
  white-space: nowrap;
}
</style>
