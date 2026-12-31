<template>
  <div class="page">
    <div class="toolbar">
      <div class="toolbar-left">
        <a-form :model="searchForm" layout="inline">
          <a-form-item v-for="q in config.queries" :key="q.columnName" :label="q.label">
            <a-input
              v-if="q.widget === 'input'"
              v-model:value="searchForm[q.columnName]"
              :placeholder="`请输入${q.label}`"
              allow-clear
              style="width: 180px"
            />
            <a-select
              v-else-if="q.widget === 'select'"
              v-model:value="searchForm[q.columnName]"
              :options="dictOptions[q.dictCode || ''] || []"
              :placeholder="`请选择${q.label}`"
              allow-clear
              style="width: 180px"
            />
            <a-range-picker
              v-else-if="q.widget === 'date-range'"
              v-model:value="searchForm[q.columnName]"
              style="width: 240px"
            />
            <a-date-picker
              v-else-if="q.widget === 'date'"
              v-model:value="searchForm[q.columnName]"
              style="width: 180px"
            />
          </a-form-item>
          <a-form-item v-if="btn('query').visible">
            <a-button type="primary" @click="onSearchClick"><SearchOutlined /> {{ btn('query').label }}</a-button>
          </a-form-item>
          <a-form-item v-if="btn('reset').visible"><a-button @click="resetSearch">{{ btn('reset').label }}</a-button></a-form-item>
          <!-- 新增按钮：位置=靠左时放这里 -->
          <a-form-item v-if="btn('add').visible && btn('add').position === 'left'">
            <a-button type="primary" @click="openAdd"><PlusOutlined /> {{ btn('add').label }}</a-button>
          </a-form-item>
        </a-form>
      </div>
      <div class="toolbar-right">
        <a-popconfirm v-if="btn('batchDelete').visible && selectedKeys.length" title="确认删除所选？" @confirm="onBatchDelete">
          <a-button danger><DeleteOutlined /> {{ btn('batchDelete').label }}({{ selectedKeys.length }})</a-button>
        </a-popconfirm>
        <a-button v-if="btn('add').visible && btn('add').position !== 'left'" type="primary" @click="openAdd"><PlusOutlined /> {{ btn('add').label }}</a-button>
        <a-button v-for="b in customButtons('toolbar')" :key="b.key" size="small" @click="runCustomAction(b.cfg)">{{ b.cfg.label }}</a-button>
      </div>
    </div>

    <a-table
      class="logic-table"
      row-key="_rowKey"
      size="small"
      :loading="loading"
      :columns="tableColumns"
      :data-source="rows"
      :pagination="pagination"
      :scroll="{ x: tableWidth, y: scrollY }"
      :row-selection="{ selectedRowKeys: selectedKeys, onChange: onSelectChange }"
      @change="onTableChange"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'action'">
          <a-space :size="4">
            <a-button v-if="btn('edit').visible" type="link" size="small" @click="openEdit(record)">{{ btn('edit').label }}</a-button>
            <a-popconfirm v-if="btn('delete').visible" title="确认删除？" @confirm="onDelete(record)">
              <a-button type="link" size="small" danger>{{ btn('delete').label }}</a-button>
            </a-popconfirm>
            <a-button v-for="b in customButtons('row')" :key="b.key" type="link" size="small" @click="runCustomAction(b.cfg, record)">{{ b.cfg.label }}</a-button>
          </a-space>
        </template>
      </template>
    </a-table>

    <!-- 新增/编辑弹窗 -->
    <a-modal
      v-model:open="formVisible"
      class="logic-form-modal"
      :title="editing ? '编辑' : '新增'"
      :width="720"
      :confirm-loading="saving"
      @ok="saveForm"
    >
      <a-form layout="vertical" class="form-pad">
        <a-form-item
          v-for="c in editableColumns"
          :key="c.columnName"
          :label="c.label"
          :required="!!c.required"
        >
          <!-- 关联字段 / 字典：下拉（配置优先级高于组件类型） -->
          <a-select
            v-if="c.refTable"
            v-model:value="form[c.columnName]"
            :options="relationOptions[c.columnName] || []"
            :placeholder="`请选择${c.label}`"
            allow-clear
            show-search
          />
          <a-select
            v-else-if="c.formWidget === 'select' || c.valueGenerate === 'dict' || c.valueGenerate === 'custom'"
            v-model:value="form[c.columnName]"
            :options="fieldOptions(c)"
            :placeholder="`请选择${c.label}`"
            allow-clear
            show-search
          />
          <a-textarea
            v-else-if="c.formWidget === 'textarea'"
            v-model:value="form[c.columnName]"
            :placeholder="`请输入${c.label}`"
            :maxlength="c.formMaxLength || undefined"
            :auto-size="{ minRows: 3, maxRows: 6 }"
            show-count
          />
          <a-input-number
            v-else-if="c.formWidget === 'number' || (!c.formWidget && c.renderType === 'number')"
            v-model:value="form[c.columnName]"
            style="width: 100%"
          />
          <a-date-picker
            v-else-if="c.formWidget === 'date'"
            v-model:value="form[c.columnName]"
            style="width: 100%"
          />
          <a-date-picker
            v-else-if="c.formWidget === 'datetime'"
            v-model:value="form[c.columnName]"
            show-time
            style="width: 100%"
          />
          <a-switch
            v-else-if="c.formWidget === 'switch'"
            v-model:checked="form[c.columnName]"
          />
          <a-input
            v-else
            v-model:value="form[c.columnName]"
            :placeholder="`请输入${c.label}`"
            :maxlength="c.formMaxLength || undefined"
          />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { computed, h, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { Badge, Tag, message } from 'ant-design-vue'
import { PlusOutlined, DeleteOutlined, SearchOutlined } from '@ant-design/icons-vue'
import type { TableColumnsType, TablePaginationConfig } from 'ant-design-vue'
import { fetchDictOptions } from '@/api/dict'
import { useTableScrollY } from '@/utils/useTableScrollY'
import { useAutoQuery } from '@/utils/useAutoQuery'
import {
  getLogicConfigByCode, logicList, logicAdd, logicEdit, logicDelete, logicDeleteBatch,
  logicRelationOptions, type LogicConfig, type ColCfg, type LogicButtonCfg, type LogicMenuItem,
} from '@/api/logicData'

const props = defineProps<{ code?: string }>()
const route = useRoute()
const { scrollY } = useTableScrollY()
// code 来源优先级：Tab 内嵌传入 > params > query > 从路径 /logic/{code} 解析（兼容动态路由）
const codeFromPath = () => {
  const m = String(route.path || '').match(/\/logic\/([^/?]+)/)
  return m ? decodeURIComponent(m[1]) : ''
}
const code = computed(() => String(props.code || route.params.code || route.query.code || codeFromPath() || ''))
const config = ref<LogicConfig>({ menu: { name: '', code: code.value, targetApp: 'both' }, columns: [], queries: [] })
const loading = ref(false)
const rows = ref<Array<Record<string, unknown>>>([])
const selectedKeys = ref<unknown[]>([])
const searchForm = reactive<Record<string, unknown>>({})
const pagination = reactive<TablePaginationConfig>({ current: 1, pageSize: 20, total: 0, showSizeChanger: true, showTotal: (t) => `共 ${t} 条` })

const dictOptions = reactive<Record<string, Array<{ label: string; value: unknown }>>>({})
const relationOptions = reactive<Record<string, Array<{ label: unknown; value: unknown }>>>({})

const visibleColumns = computed(() => config.value.columns.filter((c) => c.visible !== false))
const tableColumns = computed<TableColumnsType>(() => {
  const cols: TableColumnsType = [
    { title: '#', key: 'idx', width: 56, fixed: 'left', customRender: ({ index }: { index: number }) =>
      ((pagination.current ?? 1) - 1) * (pagination.pageSize ?? 20) + index + 1 },
  ]
  visibleColumns.value.forEach((c) => {
    const styled = c.displayStyle && c.displayStyle !== 'text'
    // 虚拟列直接显示 __label、真实关联列显示原始值；两者都不做下拉映射
    const needMap = !styled && !c.virtual && !c.refTable && hasFieldOptions(c)
    const customHeaderCell = c.headerAlign
      ? () => ({ style: { textAlign: c.headerAlign as 'left' | 'center' | 'right' } })
      : undefined
    cols.push({
      title: c.label,
      dataIndex: c.columnName,
      key: c.columnName,
      width: c.width || 120,
      align: (c.align as 'left' | 'center' | 'right') || 'left',
      ...(customHeaderCell ? { customHeaderCell } : {}),
      ...(styled
        ? { customRender: ({ text }: { text: unknown }) => renderStyled(c, text) }
        : needMap
          ? { customRender: ({ text }: { text: unknown }) => renderLabel(c, text) }
          : {}),
    })
  })
  if (showActionColumn.value) {
    cols.push({ title: '操作', key: 'action', width: 150, fixed: 'right', sorter: false, align: 'center' })
  }
  return cols
})
const tableWidth = computed(() => 56 + visibleColumns.value.reduce((n, c) => n + (c.width || 120), 0) + (showActionColumn.value ? 150 : 0))
// 新增/编辑表单字段与「列表是否显示」无关：基于全部列筛选「加入表单」的列。
// 未配置任何可编辑列时，退回所有列（兼容旧配置）。
const editableColumns = computed(() => {
  const all = config.value.columns
  // 系统生成值的字段不出现在表单，避免用户填写或被必填校验拦住
  const formCols = all.filter((c) => !c.virtual && !isSystemSource(c.valueGenerate))
  const marked = formCols.filter((c) => c.editable)
  return marked.length ? marked : formCols
})

/** 系统自动生成类值来源（与后端注册表 category=system 一致）：不进表单 */
const SYSTEM_VALUE_SOURCES = new Set(['identity', 'uuid', 'uuid_dash', 'snowflake', 'now', 'today', 'timestamp',
  'current_user_id', 'current_username', 'current_realname', 'current_org_id'])
function isSystemSource(src?: string): boolean { return !!src && SYSTEM_VALUE_SOURCES.has(src) }

/** 自定义选项 JSON -> [{label,value}] */
function parseCustomOptions(json?: string | null): Array<{ label: string; value: string }> {
  if (!json) return []
  try { return JSON.parse(json) } catch { return [] }
}
/** 字段是否有下拉选项 */
function hasFieldOptions(c: ColCfg): boolean {
  return !!(c.refTable || c.valueGenerate === 'dict'
    || c.valueGenerate === 'custom' || c.formWidget === 'select')
}
/** 在选项中按值找显示文字 */
function labelOf(opts: Array<{ label: unknown; value: unknown }>, value: unknown): unknown {
  const hit = opts.find((o) => String(o.value) === String(value))
  return hit ? hit.label : (value ?? '-')
}

// ===== 显示样式渲染 =====
interface StyleMapItem { value: string; text: string; color: string }
function parseStyleConfig(c: ColCfg): StyleMapItem[] {
  if (!c.styleConfig) return []
  try {
    const parsed = JSON.parse(c.styleConfig)
    // 兼容两种格式：裸数组 [...] 与带 mapping 外层的 {"mapping":[...]}
    const arr = Array.isArray(parsed) ? parsed : (parsed && Array.isArray(parsed.mapping) ? parsed.mapping : [])
    return arr
  } catch { return [] }
}
/** 按值找到样式映射项 */
function matchStyleMap(c: ColCfg, value: unknown): StyleMapItem | undefined {
  const maps = parseStyleConfig(c)
  return maps.find((m) => String(m.value) === String(value))
}
/** 按列的显示样式渲染单元格 */
function renderStyled(c: ColCfg, value: unknown): unknown {
  const style = c.displayStyle || 'text'
  if (style === 'text') {
    const opts = fieldOptions(c)
    return opts.length ? labelOf(opts, value) : (value ?? '-')
  }
  if (value == null || value === '') return '-'
  const hit = matchStyleMap(c, value)
  const text = hit?.text || String(value)
  if (style === 'tag') {
    return h(Tag, { color: hit?.color || 'default' }, { default: () => text })
  }
  if (style === 'dot') {
    // Badge 的 color 支持预设色名/自定义色；文字放右侧
    return h('span', { class: 'style-dot' }, [
      h(Badge, { color: hit?.color || 'default' }),
      h('span', { style: 'margin-left:6px' }, text),
    ])
  }
  if (style === 'link') {
    return h('a', { href: String(value), target: '_blank', rel: 'noopener' }, text)
  }
  return text
}

/** 字段的下拉选项：字典 / 自定义 / 关联 */
function fieldOptions(c: ColCfg): Array<{ label: unknown; value: unknown }> {
  if (c.refTable) return relationOptions[c.columnName] || []
  if (c.valueGenerate === 'dict' || c.formWidget === 'select') {
    return dictOptions[c.dictCode || ''] || []
  }
  if (c.valueGenerate === 'custom') {
    return parseCustomOptions(c.customOptions).map((o) => ({ label: o.label, value: o.value }))
  }
  return []
}
/** 列表单元格显示：把值映射为选项标签 */
function renderLabel(c: ColCfg, value: unknown): unknown {
  const opts = fieldOptions(c)
  return opts.length ? labelOf(opts, value) : (value ?? '-')
}

/** 前端基本校验：返回错误提示，空串表示通过 */
function validateField(c: ColCfg, value: unknown): string {
  if (c.required && (value == null || value === '')) return `请填写${c.label}`
  if (value == null || value === '') return ''
  const s = String(value)
  if (c.formMaxLength && s.length > c.formMaxLength) return `${c.label}不能超过 ${c.formMaxLength} 个字符`
  switch (c.validateRule) {
    case 'mobile': return /^1[3-9]\d{9}$/.test(s) ? '' : `${c.label}格式不正确（手机号）`
    case 'email': return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(s) ? '' : `${c.label}格式不正确（邮箱）`
    case 'digits': return /^\d+$/.test(s) ? '' : `${c.label}只能为数字`
    case 'url': return /^https?:\/\//i.test(s) ? '' : `${c.label}格式不正确（URL）`
    default: return ''
  }
}

// 按钮配置：默认全显示，加载时用配置覆盖
const DEFAULT_BTN: Record<string, string> = { query: '查询', reset: '重置', add: '新增', batchDelete: '批量删除', edit: '编辑', delete: '删除' }
const buttonCfg = ref<Record<string, LogicButtonCfg>>({})
// 是否显示「操作」列：关掉后整列（含表头与所有行内按钮）消失
const showActionColumn = ref(true)
function applyButtons(json?: string) {
  const cfg: Record<string, LogicButtonCfg> = {}
  for (const [k, label] of Object.entries(DEFAULT_BTN)) {
    cfg[k] = { visible: true, label }
  }
  showActionColumn.value = true
  if (json) {
    try {
      const obj = JSON.parse(json)
      if (typeof obj._showAction === 'boolean') showActionColumn.value = obj._showAction
      for (const k of Object.keys(DEFAULT_BTN)) if (obj[k]) Object.assign(cfg[k], obj[k])
      // 保留自定义按钮（custom_*）
      for (const k of Object.keys(obj)) if (k.startsWith('custom_')) cfg[k] = obj[k]
    } catch { /* ignore */ }
  }
  buttonCfg.value = cfg
}
/** 取按钮配置（未加载时用默认值，避免首屏 undefined） */
function btn(key: string): LogicButtonCfg {
  return buttonCfg.value[key] || { visible: true, label: DEFAULT_BTN[key] || key }
}

// ===== 自定义按钮（插件式）=====
/** 按位置取可见的自定义按钮 */
function customButtons(scope: 'toolbar' | 'row'): Array<{ key: string; cfg: LogicButtonCfg }> {
  return Object.entries(buttonCfg.value)
    .filter(([k, c]) => k.startsWith('custom_') && c.visible && (c.scope === scope || c.scope === 'both'))
    .map(([key, cfg]) => ({ key, cfg }))
}
/** 模板占位符替换：{code}/{pk}/{字段名} */
function fillTemplate(tpl: string, record?: Record<string, unknown>): string {
  const pk = record?.[config.value.menu.pkColumn || 'id'] ?? ''
  return tpl.replace(/\{(code|pk|[^}]+)\}/g, (_, key) => {
    if (key === 'code') return code.value
    if (key === 'pk') return String(pk ?? '')
    return String(record?.[key] ?? '')
  })
}
/** 执行自定义按钮动作 */
async function runCustomAction(cfg: LogicButtonCfg, record?: Record<string, unknown>) {
  const action = cfg.action
  const params = cfg.params || {}
  if (!action) { message.warning('该按钮未配置功能'); return }
  try {
    if (action === 'print') {
      window.print()
    } else if (action === 'link') {
      const url = fillTemplate(String(params.url || ''), record)
      if (!url) { message.warning('未配置链接地址'); return }
      window.open(url, String(params.target || '_blank'))
    } else if (action === 'reload') {
      loadData()
    } else if (action === 'request') {
      const confirm = String(params.confirm || '')
      if (confirm && !(await new Promise<boolean>((resolve) => {
        // 用原生 confirm 避免异步弹窗依赖
        resolve(window.confirm(confirm))
      }))) return
      const url = fillTemplate(String(params.url || ''), record)
      const method = String(params.method || 'POST').toUpperCase()
      const { default: http } = await import('@/utils/request')
      await http({ url, method, data: method === 'GET' ? undefined : (record || {}) })
      message.success('执行成功')
      loadData()
    } else {
      message.warning('未知按钮功能：' + action)
    }
  } catch (e: unknown) {
    message.error('执行失败：' + ((e as Error)?.message || '请检查配置'))
  }
}

async function loadConfig() {
  const { data } = await getLogicConfigByCode(code.value)
  const cfg = data.result ?? data.data
  if (!cfg) { message.error('逻辑菜单配置不存在或未启用'); return }
  config.value = cfg
  applyButtons((cfg.menu as LogicMenuItem & { buttons?: string }).buttons)
  // 浏览器标签页标题由 BasicLayout 统一按菜单树里的真实名称同步（cfg.menu.name 是占位编码，不可用）
  // 拉字典选项
  const dictCodes = new Set<string>()
  cfg.columns?.forEach((c: ColCfg) => {
    if (c.dictCode && (c.formWidget === 'select' || c.valueGenerate === 'dict')) dictCodes.add(c.dictCode)
  })
  cfg.queries?.forEach((q: { widget: string; dictCode?: string }) => { if (q.widget === 'select' && q.dictCode) dictCodes.add(q.dictCode) })
  await Promise.all([...dictCodes].map(async (dc) => {
    // 逻辑菜单字段多为字符串枚举（如 doctor/therapist），必须用字符串值；
    // 默认 asNumber=true 会把非数字 itemValue 转成 NaN，导致 Select 展开报错
    const res = await fetchDictOptions(dc, false)
    dictOptions[dc] = res.options.map((o) => ({ label: o.label, value: o.value }))
  }))
  // 拉关联选项（关联已内聚到列，按 columnName 查）
  const relCols = cfg.columns?.filter((c: ColCfg) => c.refTable) || []
  await Promise.all(relCols.map(async (c: ColCfg) => {
    const { data: rd } = await logicRelationOptions(code.value, c.columnName)
    const list = (rd.result ?? rd.data ?? []) as Array<{ key: unknown; label: unknown }>
    relationOptions[c.columnName] = list.map((x) => ({ label: x.label, value: x.key }))
  }))
}

async function loadData() {
  loading.value = true
  try {
    const params: Record<string, unknown> = {}
    for (const [k, v] of Object.entries(searchForm)) {
      if (v != null && v !== '') params[k] = v
    }
    const { data } = await logicList({ code: code.value, pageNo: pagination.current ?? 1, pageSize: pagination.pageSize ?? 20, params })
    const res = data.result ?? data.data
    if (res) {
      rows.value = (res.records || []).map((r, i) => ({ ...r, _rowKey: r[config.value.menu.pkColumn || 'id'] ?? i }))
      pagination.total = res.total || 0
    }
  } finally { loading.value = false }
}

// 输入即查询（防抖 300ms）：搜索条件变化自动查询，查询/重置按钮复用同一触发器
function doSearch() { pagination.current = 1; return loadData() }
const triggerSearch = useAutoQuery(searchForm, doSearch)
function onSearchClick() { triggerSearch() }

function resetSearch() {
  Object.keys(searchForm).forEach((k) => delete searchForm[k])
  triggerSearch()
}
function onTableChange(p: TablePaginationConfig) {
  pagination.current = p.current ?? 1
  pagination.pageSize = p.pageSize ?? 20
  loadData()
}
function onSelectChange(keys: unknown[]) { selectedKeys.value = keys }

// ---- 表单 ----
const formVisible = ref(false)
const editing = ref(false)
const saving = ref(false)
const form = reactive<Record<string, unknown>>({})

function cleanForm() { Object.keys(form).forEach((k) => delete form[k]) }
function openAdd() {
  editing.value = false
  cleanForm()
  // 按配置预填默认值（自定义选项/字典/手工都可配 defaultValue）
  editableColumns.value.forEach((c) => { if (c.defaultValue != null && c.defaultValue !== '') form[c.columnName] = c.defaultValue })
  formVisible.value = true
}
function openEdit(record: Record<string, unknown>) {
  editing.value = true; cleanForm()
  editableColumns.value.forEach((c) => { form[c.columnName] = record[c.columnName] })
  formVisible.value = true
}
async function saveForm() {
  // 基本校验：逐字段检查必填与规则
  for (const c of editableColumns.value) {
    const err = validateField(c, form[c.columnName])
    if (err) { message.warning(err); return }
  }
  saving.value = true
  try {
    const row = { ...form }
    if (editing.value) row[config.value.menu.pkColumn || 'id'] = form[config.value.menu.pkColumn || 'id']
    const { data } = editing.value ? await logicEdit(code.value, row) : await logicAdd(code.value, row)
    if (data.success) { message.success('已保存'); formVisible.value = false; loadData() }
  } catch (e) {
    message.error('保存失败：' + (e as Error)?.message || '保存失败')
  } finally { saving.value = false }
}
async function onDelete(record: Record<string, unknown>) {
  const id = record[config.value.menu.pkColumn || 'id']
  try {
    const { data } = await logicDelete(code.value, id)
    if (data.success) { message.success('已删除'); loadData() }
  } catch (e) { message.error('删除失败：' + (e as Error)?.message || '删除失败') }
}
async function onBatchDelete() {
  const ids = selectedKeys.value
  try {
    const { data } = await logicDeleteBatch(code.value, ids as unknown[])
    if (data.success) { message.success('已删除'); selectedKeys.value = []; loadData() }
  } catch (e) { message.error('删除失败：' + (e as Error)?.message || '删除失败') }
}

onMounted(async () => { await loadConfig(); await loadData() })
</script>

<style scoped>
.form-pad { padding-top: 8px; }
/* 搜索区在左、操作按钮在右，两端对齐；搜索项多时自动换行不挤压按钮 */
.toolbar { display: flex; align-items: flex-start; justify-content: space-between; gap: 16px; flex-wrap: wrap; margin-bottom: 12px; }
.toolbar-left { flex: 1; min-width: 0; }
.toolbar-right { flex: none; display: flex; align-items: center; gap: 8px; }
</style>

<style>
.logic-form-modal .ant-modal-content { display: flex; flex-direction: column; max-height: 86vh; }
.logic-form-modal .ant-modal-header { flex: none; }
.logic-form-modal .ant-modal-body { flex: 1; min-height: 0; overflow-y: auto; }
.logic-form-modal .ant-modal-footer { flex: none; }

/* ===== 逻辑菜单列表：卡片式圆角 + 跟随品牌主题色（CSS 变量 --brand-*） ===== */
/* 外层容器与表格本体都加圆角，overflow 裁掉表头/表体的方角 */
.logic-table .ant-table-wrapper,
.logic-table .ant-table,
.logic-table .ant-table-container {
  border-radius: var(--brand-radius-lg, 12px);
  overflow: hidden;
}
.logic-table .ant-table {
  border: 1px solid var(--brand-border, #dbe4ee);
  background: var(--brand-panel, #ffffff);
}
/* 表头：主色浅底 + 主色文字（改 brand.ts 即全站生效） */
.logic-table .ant-table-thead > tr > th {
  background: var(--brand-primary-soft, #ccfbf1) !important;
  font-weight: 600;
  color: var(--brand-primary, #0f766e);
  padding-top: 9px; padding-bottom: 9px;
  border-bottom: 1px solid var(--brand-border, #dbe4ee) !important;
}
.logic-table .ant-table-thead > tr > th::before { display: none !important; }
/* 表体：斑马纹淡底，行高更舒展 */
.logic-table .ant-table-tbody > tr > td {
  padding-top: 8px; padding-bottom: 8px;
  border-bottom: 1px solid var(--brand-border, #dbe4ee);
}
.logic-table .ant-table-tbody > tr:nth-child(even) > td { background: #f7fbfa; }
.logic-table .ant-table-tbody > tr:hover > td { background: var(--brand-primary-soft, #ccfbf1) !important; }
/* 逻辑菜单未启用排序，隐藏表头排序图标（那两个小三角） */
.logic-table .ant-table-column-sorter { display: none !important; }
.logic-table .ant-table-column-sorters { padding: 0; }
</style>
