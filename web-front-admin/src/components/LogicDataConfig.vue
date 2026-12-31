<template>
  <div class="logic-data-config">
    <a-tabs v-model:activeKey="activeTab" size="small" class="cfg-tabs">
      <a-tab-pane key="fields" tab="字段配置">
      <!-- 数据源（与字段列表合并） -->
        <a-form layout="vertical" class="cfg-form cfg-source-form">
          <a-row :gutter="16">
            <a-col :span="8">
              <a-form-item label="数据源 Schema" required>
                <a-select v-model:value="config.tableSchema" @change="onSchemaChange" :options="schemaOptions" placeholder="选择 schema" />
              </a-form-item>
            </a-col>
            <a-col :span="8">
              <a-form-item label="数据源表" required>
                <a-select v-model:value="config.tableName" @change="onTableChange" :options="tableOptions" placeholder="选择表" :disabled="!config.tableSchema" />
              </a-form-item>
            </a-col>
            <a-col :span="8">
              <a-form-item label="主键字段">
                <a-input v-model:value="config.pkColumn" placeholder="默认 id" />
              </a-form-item>
            </a-col>
          </a-row>
        </a-form>

        <!-- 字段列表 -->
        <div class="cfg-toolbar">
          <span class="dim">按表字段顺序展示，勾选要显示的列并用「顺序」设置它在前台的位置</span>
        </div>
        <!-- 列标题行：与下方每行控件严格对齐 -->
        <div v-if="columns.length" class="cfg-col-head">
          <span>顺序</span>
          <span>字段名</span>
          <span>表头名</span>
          <span>渲染类型</span>
          <span>宽度</span>
          <span>显示</span>
          <span>值来源</span>
          <span>操作</span>
        </div>
        <div v-if="!columns.length" class="empty-hint">还没有列，点下方「添加列」开始配置</div>
        <div v-for="(c, i) in columns" :key="c.__uid" class="cfg-col-item">
              <div class="cfg-row cfg-row-grid">
                <a-input-number v-model:value="c.sortNo" placeholder="-" :min="0" style="width: 100%" :disabled="!c.visible" />
                <a-tag v-if="c.virtual" color="processing" class="virtual-tag">关联名称 · {{ c.refColumn }}</a-tag>
                <a-select v-else v-model:value="c.columnName" placeholder="字段" :options="fieldOptions" @change="onColumnFieldChange(c)" />
                <a-input v-model:value="c.label" placeholder="表头名" />
                <a-select v-model:value="c.renderType">
                  <a-select-option v-for="r in renderTypes" :key="r.value" :value="r.value">{{ r.label }}</a-select-option>
                </a-select>
                <a-input-number v-model:value="c.width" placeholder="宽度" />
                <a-checkbox v-model:checked="c.visible">显示</a-checkbox>
                <a-select v-model:value="c.valueGenerate" placeholder="值来源" :options="valueGenerateOptions"
                  :disabled="false" :title="isSysValueSource(c.valueGenerate) ? '系统自动生成，新增时无需填写' : '新增时该字段的值从哪来'" />
                <span class="cfg-row-actions">
                  <a-tooltip :title="c.displayStyle && c.displayStyle !== 'text' ? '显示样式（已配置）' : '显示样式'">
                    <a-button size="small" :type="c.displayStyle && c.displayStyle !== 'text' ? 'primary' : 'default'" @click="toggleStyleRow(c.__uid!)"><BgColorsOutlined /></a-button>
                  </a-tooltip>
                  <a-tooltip :title="c.refTable ? '关联配置（已配置）' : '关联配置'">
                    <a-button size="small" :type="c.refTable ? 'primary' : 'default'" @click="toggleRelRow(c.__uid!)"><LinkOutlined /></a-button>
                  </a-tooltip>
                  <a-tooltip :title="c.editable ? '表单配置（已启用）' : '表单配置'">
                    <a-button size="small" :type="c.editable ? 'primary' : 'default'" @click="toggleFormRow(c.__uid!)"><SettingOutlined /></a-button>
                  </a-tooltip>
                  <a-button type="text" danger @click="columns.splice(i, 1)"><DeleteOutlined /></a-button>
                </span>
              </div>
              <div v-if="expandedFormRows.has(c.__uid!)" class="cfg-form-config">
                <span class="cfg-form-label">新增/编辑表单：</span>
                <a-checkbox v-model:checked="c.editable">加入表单</a-checkbox>
                <template v-if="c.editable">
                  <!-- 系统生成类：不进表单，无需配置表单控件 -->
                  <a-alert v-if="isSysValueSource(c.valueGenerate)" type="info" show-icon
                    :message="`值来源为「${sysSourceLabel(c.valueGenerate)}」：新增时系统自动生成，无需加入表单`" class="cfg-inline-alert" />
                  <template v-else>
                    <a-checkbox v-model:checked="c.required">必填</a-checkbox>
                    <a-select v-model:value="c.formWidget" placeholder="组件类型" style="width: 130px" :options="formWidgets" />
                    <a-input-number v-model:value="c.formMaxLength" placeholder="最大长度" style="width: 120px" :min="1" />
                    <a-select v-model:value="c.validateRule" placeholder="校验规则" style="width: 130px" :options="validateRules" allow-clear />
                    <!-- 值来源=字典：选字典类型 + 默认值 -->
                    <template v-if="c.valueGenerate === 'dict'">
                      <a-select v-model:value="c.dictCode" placeholder="选择字典" style="width: 160px" :options="dictOptions" show-search />
                      <a-select v-model:value="c.defaultValue" placeholder="默认值(可选)" style="width: 160px" allow-clear
                        :options="dictItemOptions(c.dictCode)" />
                    </template>
                    <!-- 值来源=自定义：配置选项组 + 默认值 -->
                    <template v-else-if="c.valueGenerate === 'custom'">
                      <div class="opt-editor">
                        <div class="opt-head"><span>显示文字</span><span>值</span><span></span></div>
                        <div v-for="(opt, oi) in ensureCustomOpts(c.__uid!)" :key="oi" class="opt-row">
                          <a-input v-model:value="opt.label" placeholder="如 男" size="small" />
                          <a-input v-model:value="opt.value" placeholder="如 1" size="small" />
                          <a-button type="text" size="small" danger @click="removeOpt(c.__uid!, oi)"><DeleteOutlined /></a-button>
                        </div>
                        <a-button type="dashed" size="small" @click="addOpt(c.__uid!)"><PlusOutlined /> 添加选项</a-button>
                      </div>
                      <a-select v-model:value="c.defaultValue" placeholder="默认值(可选)" style="width: 160px" allow-clear
                        :options="ensureCustomOpts(c.__uid!).map(o => ({ label: o.label || o.value, value: o.value }))" />
                    </template>
                    <!-- 值来源=手工：默认值输入 -->
                    <a-input v-else v-model:value="c.defaultValue" placeholder="默认值(可选)" style="width: 160px" />
                  </template>
                </template>
              </div>
              <!-- 关联配置：本字段作为外键，显示关联表的字段 -->
              <div v-if="expandedRelRows.has(c.__uid!)" class="cfg-form-config rel-config">
                <span class="cfg-form-label">关联配置：</span>
                <a-auto-complete v-model:value="c.refSchema" placeholder="关联Schema(默认public)" style="width: 150px"
                  :options="schemaOptions" :get-popup-container="popupToBody" :dropdown-match-select-width="false"
                  dropdown-class-name="default-value-dropdown" @change="onRefSchemaChange(c)" />
                <a-auto-complete v-model:value="c.refTable" placeholder="关联表名(如 sys_org)" style="width: 160px"
                  :options="relOpts(c.__uid!).tables" :get-popup-container="popupToBody" :dropdown-match-select-width="false"
                  dropdown-class-name="default-value-dropdown" @change="onRefTableChange(c)" />
                <a-auto-complete v-model:value="c.refKey" placeholder="关联键(默认id)" style="width: 130px"
                  :options="relOpts(c.__uid!).fields" :get-popup-container="popupToBody" :dropdown-match-select-width="false"
                  dropdown-class-name="default-value-dropdown" />
                <a-auto-complete v-model:value="c.refDisplay" placeholder="显示字段(如 org_name)" style="width: 160px"
                  :options="relOpts(c.__uid!).fields" :get-popup-container="popupToBody" :dropdown-match-select-width="false"
                  dropdown-class-name="default-value-dropdown" />
                <a-button v-if="c.refTable" type="text" size="small" danger @click="clearRel(c)">清除关联</a-button>
                <a-button v-if="c.refTable && !hasVirtualRefCol(c)" type="dashed" size="small" @click="addVirtualRefCol(c)"><PlusOutlined /> 添加关联名称列</a-button>
              </div>
              <!-- 显示样式：Tag/状态点/链接 + 值映射 + 表头/内容对齐 -->
              <div v-if="expandedStyleRows.has(c.__uid!)" class="cfg-form-config style-config">
                <span class="cfg-form-label">显示样式：</span>
                <a-select v-model:value="c.displayStyle" placeholder="样式" style="width: 120px" :options="displayStyles" />
                <span class="cfg-form-label">表头对齐</span>
                <a-select v-model:value="c.headerAlign" placeholder="跟随内容" style="width: 110px" :options="alignOptions" allow-clear />
                <span class="cfg-form-label">内容对齐</span>
                <a-select v-model:value="c.align" placeholder="左" style="width: 110px" :options="alignOptions" allow-clear />
                <template v-if="c.displayStyle && c.displayStyle !== 'text'">
                  <div class="style-map-editor">
                    <div class="style-map-head">
                      <span>原值</span>
                      <span>显示文字</span>
                      <span>颜色</span>
                      <span></span>
                    </div>
                    <div v-for="(m, mi) in ensureStyleMap(c.__uid!)" :key="mi" class="style-map-row">
                      <a-input v-model:value="m.value" placeholder="如 1 / M / 男" size="small" />
                      <a-input v-model:value="m.text" placeholder="显示文字(可空=原值)" size="small" />
                      <a-select v-model:value="m.color" size="small" :options="tagColors.map(x => ({ label: x, value: x }))" />
                      <a-button type="text" size="small" danger @click="removeStyleMap(c.__uid!, mi)"><DeleteOutlined /></a-button>
                    </div>
                    <a-button type="dashed" size="small" @click="addStyleMap(c.__uid!)"><PlusOutlined /> 添加映射</a-button>
                  </div>
                </template>
              </div>
        </div>
        <a-button type="dashed" size="small" class="cfg-add-bottom" @click="addColumn"><PlusOutlined /> 添加列</a-button>
      </a-tab-pane>

      <a-tab-pane key="queries" tab="查询与操作">
      <!-- 查询与操作 -->
        <div class="cfg-toolbar">
          <span class="dim">配置列表上方的查询条件与操作按钮</span>
          <a-button type="dashed" size="small" @click="addQuery"><PlusOutlined /> 添加条件</a-button>
        </div>
        <div v-if="!queries.length" class="empty-hint">还没有查询条件</div>
        <draggable v-model="queries" item-key="__uid" handle=".drag-handle" ghost-class="cfg-ghost" :animation="150">
          <template #item="{ element: q, index: i }">
            <div :key="q.__uid" class="cfg-row">
              <span class="drag-handle" title="拖拽调整查询条件顺序"><HolderOutlined /></span>
              <a-select v-model:value="q.columnName" placeholder="字段" :options="fieldOptions" style="width: 160px" />
              <a-input v-model:value="q.label" placeholder="搜索标签" style="width: 130px" />
              <a-select v-model:value="q.widget" style="width: 110px">
                <a-select-option v-for="w in widgets" :key="w.value" :value="w.value">{{ w.label }}</a-select-option>
              </a-select>
              <a-select v-model:value="q.matchType" style="width: 120px">
                <a-select-option v-for="m in matchTypes" :key="m.value" :value="m.value">{{ m.label }}</a-select-option>
              </a-select>
              <a-select v-if="q.widget === 'select'" v-model:value="q.dictCode" placeholder="字典" style="width: 140px" :options="dictOptions" />
              <span class="cfg-row-actions">
                <a-tooltip title="上移">
                  <a-button type="text" size="small" :disabled="i === 0" @click="moveQuery(i, -1)"><UpOutlined /></a-button>
                </a-tooltip>
                <a-tooltip title="下移">
                  <a-button type="text" size="small" :disabled="i === queries.length - 1" @click="moveQuery(i, 1)"><DownOutlined /></a-button>
                </a-tooltip>
                <a-button type="text" danger @click="queries.splice(i, 1)"><DeleteOutlined /></a-button>
              </span>
            </div>
          </template>
        </draggable>

        <!-- 工具栏按钮（表格上方） -->
        <a-divider orientation="left" class="sec-divider">工具栏按钮（表格上方）</a-divider>
        <div class="btn-group-hint">以下按钮显示在列表上方的工具栏</div>
        <div class="btn-cfg-row"><span class="btn-cfg-name">查询</span>
          <a-checkbox v-model:checked="buttonCfg.query.visible">显示</a-checkbox>
          <a-input v-model:value="buttonCfg.query.label" placeholder="按钮文本" style="width: 140px" />
        </div>
        <div class="btn-cfg-row"><span class="btn-cfg-name">重置</span>
          <a-checkbox v-model:checked="buttonCfg.reset.visible">显示</a-checkbox>
          <a-input v-model:value="buttonCfg.reset.label" placeholder="按钮文本" style="width: 140px" />
        </div>
        <div class="btn-cfg-row"><span class="btn-cfg-name">新增</span>
          <a-checkbox v-model:checked="buttonCfg.add.visible">显示</a-checkbox>
          <a-input v-model:value="buttonCfg.add.label" placeholder="按钮文本" style="width: 140px" />
          <a-select v-model:value="buttonCfg.add.position" style="width: 100px">
            <a-select-option value="left">靠左</a-select-option>
            <a-select-option value="right">靠右</a-select-option>
          </a-select>
        </div>
        <div class="btn-cfg-row"><span class="btn-cfg-name">批量删除</span>
          <a-checkbox v-model:checked="buttonCfg.batchDelete.visible">显示</a-checkbox>
          <a-input v-model:value="buttonCfg.batchDelete.label" placeholder="按钮文本" style="width: 140px" />
        </div>
        <div v-for="cb in toolbarCustomBtns" :key="cb.key" class="custom-btn-card">
          <div class="btn-cfg-row">
            <span class="btn-cfg-name">自定义</span>
            <a-input v-model:value="cb.cfg.label" placeholder="按钮文本" style="width: 130px" />
            <a-select v-model:value="cb.cfg.action" placeholder="选择功能" style="width: 150px"
              :options="buttonActionOptions" @change="onCustomActionChange(cb)" />
            <a-checkbox v-model:checked="cb.cfg.visible">显示</a-checkbox>
            <a-select v-model:value="cb.cfg.scope" style="width: 84px">
              <a-select-option value="toolbar">工具栏</a-select-option>
              <a-select-option value="row">行内</a-select-option>
            </a-select>
            <a-button type="text" size="small" danger @click="removeCustomButton(cb.key)"><DeleteOutlined /></a-button>
          </div>
          <div v-for="p in actionParams(cb.cfg.action)" :key="p.name" class="btn-cfg-row param-row">
            <span class="btn-cfg-name">{{ p.label }}</span>
            <a-select v-if="p.options" v-model:value="cb.cfg.params![p.name]" :options="p.options" style="width: 200px" allow-clear />
            <a-input v-else v-model:value="cb.cfg.params![p.name]" :placeholder="p.placeholder" style="width: 240px" />
          </div>
        </div>
        <a-button type="dashed" size="small" @click="addCustomButton('toolbar')"><PlusOutlined /> 添加工具栏按钮</a-button>

        <!-- 行内按钮（每行操作列） -->
        <a-divider orientation="left" class="sec-divider">行内按钮（每行操作列）</a-divider>
        <div class="btn-group-hint">以下按钮显示在每一行的「操作」列；关闭操作列会隐藏整列</div>
        <div class="btn-cfg-row">
          <span class="btn-cfg-name">操作列</span>
          <a-checkbox v-model:checked="showActionColumn">显示「操作」列</a-checkbox>
        </div>
        <div class="btn-cfg-row"><span class="btn-cfg-name">编辑</span>
          <a-checkbox v-model:checked="buttonCfg.edit.visible">显示</a-checkbox>
          <a-input v-model:value="buttonCfg.edit.label" placeholder="按钮文本" style="width: 140px" />
        </div>
        <div class="btn-cfg-row"><span class="btn-cfg-name">删除</span>
          <a-checkbox v-model:checked="buttonCfg.delete.visible">显示</a-checkbox>
          <a-input v-model:value="buttonCfg.delete.label" placeholder="按钮文本" style="width: 140px" />
        </div>
        <div v-for="cb in rowCustomBtns" :key="cb.key" class="custom-btn-card">
          <div class="btn-cfg-row">
            <span class="btn-cfg-name">自定义</span>
            <a-input v-model:value="cb.cfg.label" placeholder="按钮文本" style="width: 130px" />
            <a-select v-model:value="cb.cfg.action" placeholder="选择功能" style="width: 150px"
              :options="buttonActionOptions" @change="onCustomActionChange(cb)" />
            <a-checkbox v-model:checked="cb.cfg.visible">显示</a-checkbox>
            <a-select v-model:value="cb.cfg.scope" style="width: 84px">
              <a-select-option value="toolbar">工具栏</a-select-option>
              <a-select-option value="row">行内</a-select-option>
            </a-select>
            <a-button type="text" size="small" danger @click="removeCustomButton(cb.key)"><DeleteOutlined /></a-button>
          </div>
          <div v-for="p in actionParams(cb.cfg.action)" :key="p.name" class="btn-cfg-row param-row">
            <span class="btn-cfg-name">{{ p.label }}</span>
            <a-select v-if="p.options" v-model:value="cb.cfg.params![p.name]" :options="p.options" style="width: 200px" allow-clear />
            <a-input v-else v-model:value="cb.cfg.params![p.name]" :placeholder="p.placeholder" style="width: 240px" />
          </div>
        </div>
        <a-button type="dashed" size="small" @click="addCustomButton('row')"><PlusOutlined /> 添加行内按钮</a-button>
      </a-tab-pane>

    </a-tabs>
  </div>
</template>

<script setup lang="ts">
import { computed, reactive, ref, watch } from 'vue'
import { message } from 'ant-design-vue'
import draggable from 'vuedraggable'
import { PlusOutlined, DeleteOutlined, HolderOutlined, UpOutlined, DownOutlined, SettingOutlined, LinkOutlined, BgColorsOutlined } from '@ant-design/icons-vue'
import {
  getLogicConfigByMenuId, listValueGenerators, listButtonActions,
  type LogicMenuColumn, type LogicMenuQuery,
} from '@/api/logicMenu'
import { listSchemas, listTables, getTableDetail } from '@/api/dyntable'
import { listDicts, fetchDictOptions } from '@/api/dict'

// 由父组件（菜单管理弹窗）在保存时取走这份配置
interface DataConfig {
  code: string
  pkColumn: string
  tableSchema: string
  tableName: string
  columns: LogicMenuColumn[]
  queries: LogicMenuQuery[]
  buttons?: string
}
// 显示列/查询条件在前端需要稳定 key，附加临时 __uid（提交时剔除）
type ColumnRow = LogicMenuColumn & { __uid?: string }
type QueryRow = LogicMenuQuery & { __uid?: string }
let rowUidSeq = 0
function nextRowUid(prefix = 'row') { rowUidSeq += 1; return `${prefix}-${Date.now()}-${rowUidSeq}` }
function nextColumnUid() { return nextRowUid('lc') }
function nextQueryUid() { return nextRowUid('lq') }

function moveIn(list: Array<{ __uid?: string }>, idx: number, delta: number) {
  const target = idx + delta
  if (target < 0 || target >= list.length) return
  ;[list[idx], list[target]] = [list[target], list[idx]]
}
function moveQuery(idx: number, delta: number) { moveIn(queries as QueryRow[], idx, delta) }

const config = reactive<DataConfig>({ code: '', pkColumn: 'id', tableSchema: '', tableName: '', columns: [], queries: [] })
const columns = reactive<ColumnRow[]>([])
const queries = reactive<QueryRow[]>([])

// 页面按钮配置：内置按钮 + 自定义插件按钮
interface BtnCfg {
  visible: boolean; label: string; position?: 'left' | 'right'
  action?: string; params?: Record<string, unknown>; scope?: 'toolbar' | 'row' | 'both'
}
function defaultButtons(): Record<string, BtnCfg> {
  return {
    query: { visible: true, label: '查询' },
    reset: { visible: true, label: '重置' },
    add: { visible: true, label: '新增', position: 'right' },
    batchDelete: { visible: true, label: '批量删除' },
    edit: { visible: true, label: '编辑' },
    delete: { visible: true, label: '删除' },
  }
}
const buttonCfg = reactive<Record<string, BtnCfg>>(defaultButtons())
interface CustomBtn { key: string; cfg: BtnCfg }
const customButtons = ref<CustomBtn[]>([])
/** 是否显示「操作」列（含表头与所有行内按钮），关掉后整列消失 */
const showActionColumn = ref(true)

// 按钮动作插件元数据（后端注册表动态拉取）
const buttonActionOptions = ref<Array<{ value: string; label: string; scope: string; params?: Array<{ name: string; label: string; type: string; required: boolean; placeholder?: string; options?: Array<{ value: string; label: string }> }> }>>([])
function actionParams(action?: string) { return buttonActionOptions.value.find((o) => o.value === action)?.params || [] }
function onCustomActionChange(cb: CustomBtn) {
  const opt = buttonActionOptions.value.find((o) => o.value === cb.cfg.action)
  if (!opt) return
  if (!cb.cfg.label || cb.cfg.label.startsWith('自定义')) cb.cfg.label = opt.label
  cb.cfg.scope = (opt.scope === 'both' ? 'toolbar' : opt.scope) as BtnCfg['scope']
  cb.cfg.params = {}
}
async function loadButtonActions() {
  try {
    const { data } = await listButtonActions()
    buttonActionOptions.value = data.result ?? data.data ?? []
  } catch { buttonActionOptions.value = [] }
}
function addCustomButton(scope: 'toolbar' | 'row' = 'toolbar') {
  const key = 'custom_' + Date.now().toString(36) + Math.floor(Math.random() * 1e6).toString(36)
  customButtons.value.push({ key, cfg: { visible: true, label: '自定义按钮', action: '', scope, params: {} } })
}
function removeCustomButton(key: string) {
  customButtons.value = customButtons.value.filter((b) => b.key !== key)
}
// 自定义按钮按位置分组显示（scope=row 归行内，其余归工具栏）
const toolbarCustomBtns = computed(() => customButtons.value.filter((b) => b.cfg.scope !== 'row'))
const rowCustomBtns = computed(() => customButtons.value.filter((b) => b.cfg.scope === 'row'))

function loadButtons(json?: string) {
  Object.assign(buttonCfg, defaultButtons())
  customButtons.value = []
  showActionColumn.value = true
  if (!json) return
  try {
    const obj = JSON.parse(json)
    if (typeof obj._showAction === 'boolean') showActionColumn.value = obj._showAction
    for (const k of Object.keys(defaultButtons())) {
      if (obj[k]) Object.assign(buttonCfg[k], obj[k])
    }
    for (const k of Object.keys(obj)) {
      if (k.startsWith('custom_')) {
        customButtons.value.push({ key: k, cfg: { visible: true, label: '', scope: 'toolbar', params: {}, ...obj[k] } })
      }
    }
  } catch { /* ignore */ }
}
function serializeButtons(): string {
  const all: Record<string, unknown> = { ...buttonCfg, _showAction: showActionColumn.value }
  customButtons.value.forEach((b) => { all[b.key] = b.cfg })
  return JSON.stringify(all)
}

const activeTab = ref('fields')
const schemaOptions = ref<{ label: string; value: string }[]>([])
const tableOptions = ref<{ label: string; value: string }[]>([])
const fieldOptions = ref<{ label: string; value: string }[]>([])
/** 字段名 -> 数据库字段长度（字符类型=maxLength，numeric=precision），用于表单最大长度默认值 */
const fieldLenMap = ref<Record<string, number | null>>({})
const dictOptions = ref<{ label: string; value: string }[]>([])
/** 关联配置每行独立的表/字段下拉选项：uid -> { tables, fields } */
const relOptsMap = reactive<Record<string, { tables: { label: string; value: string }[]; fields: { label: string; value: string }[] }>>({})
function relOpts(uid?: string): { tables: { label: string; value: string }[]; fields: { label: string; value: string }[] } {
  if (!uid) return { tables: [], fields: [] }
  if (!relOptsMap[uid]) relOptsMap[uid] = { tables: [], fields: [] }
  return relOptsMap[uid]
}
// 下拉挂到 body，避免被弹窗/表格的 overflow 裁剪
function popupToBody() { return document.body }

/** 关联 schema 变化：重新加载该 schema 下的表，清空已选表/字段 */
async function onRefSchemaChange(c: ColumnRow) {
  const o = relOpts(c.__uid)
  o.fields = []
  c.refTable = ''; c.refKey = ''; c.refDisplay = ''
  if (!c.refSchema) { o.tables = []; return }
  try {
    const { data } = await listTables(c.refSchema)
    o.tables = (data.result ?? data.data ?? []).map((x: { tableName: string; comment: string | null }) => ({
      label: x.comment ? `${x.tableName}（${x.comment}）` : x.tableName, value: x.tableName,
    }))
  } catch { o.tables = [] }
}

/** 关联表变化：重新加载该表的字段，清空已选键/显示字段 */
async function onRefTableChange(c: ColumnRow) {
  const o = relOpts(c.__uid)
  o.fields = []
  c.refKey = ''; c.refDisplay = ''
  if (!c.refTable) return
  try {
    const { data } = await getTableDetail(c.refSchema || 'public', c.refTable)
    const detail = data.result ?? data.data
    o.fields = ((detail?.columns ?? []) as Array<{ name: string; comment: string | null }>).map((f) => ({
      label: f.comment ? `${f.name}（${f.comment}）` : f.name, value: f.name,
    }))
  } catch { o.fields = [] }
}


// 表单组件与基本校验选项
const formWidgets = [
  { value: 'input', label: '输入框' }, { value: 'textarea', label: '多行文本' },
  { value: 'number', label: '数字' }, { value: 'select', label: '下拉框' },
  { value: 'date', label: '日期' }, { value: 'datetime', label: '日期时间' },
  { value: 'switch', label: '开关' },
]
const validateRules = [
  { value: '', label: '无校验' }, { value: 'mobile', label: '手机号' },
  { value: 'email', label: '邮箱' }, { value: 'digits', label: '仅数字' },
  { value: 'url', label: 'URL' },
]
// 值来源选项：统一入口，静态兜底，打开时从后端插件注册表动态拉取（含 category）
const valueGenerateOptions = ref<Array<{ value: string; label: string; category?: string }>>([
  { value: 'manual', label: '手工填写', category: 'user' },
  { value: 'dict', label: '字典下拉', category: 'user' },
  { value: 'custom', label: '自定义选项', category: 'user' },
  { value: 'identity', label: '自增(数据库)', category: 'system' },
  { value: 'uuid', label: 'UUID(自动生成)', category: 'system' },
  { value: 'snowflake', label: '雪花ID(自动生成)', category: 'system' },
])

/** 是否系统自动生成类值来源（不进表单） */
function isSysValueSource(src?: string): boolean {
  if (!src) return false
  return valueGenerateOptions.value.find((o) => o.value === src)?.category === 'system'
}
function sysSourceLabel(src?: string): string {
  return valueGenerateOptions.value.find((o) => o.value === src)?.label || src || ''
}
/** 字典码 -> 字典项选项（用于默认值下拉） */
const dictItemsCache = reactive<Record<string, Array<{ label: string; value: string }>>>({})
function dictItemOptions(dictCode?: string): Array<{ label: string; value: string }> {
  return dictCode ? (dictItemsCache[dictCode] || []) : []
}
// 自定义选项编辑态：uid -> [{label,value}]，提交时序列化进 customOptions，加载时反序列化
const customOptsMap = reactive<Record<string, Array<{ label: string; value: string }>>>({})
function ensureCustomOpts(uid: string): Array<{ label: string; value: string }> {
  if (!customOptsMap[uid]) customOptsMap[uid] = []
  return customOptsMap[uid]
}
function addOpt(uid: string) { ensureCustomOpts(uid).push({ label: '', value: '' }) }
function removeOpt(uid: string, i: number) { ensureCustomOpts(uid).splice(i, 1) }
// 展开了表单配置的行（按 __uid）
const expandedFormRows = ref<Set<string>>(new Set())
function toggleFormRow(uid: string) {
  const s = expandedFormRows.value
  if (s.has(uid)) s.delete(uid); else s.add(uid)
  expandedFormRows.value = new Set(s)
}
// 展开了关联配置的行（按 __uid）
const expandedRelRows = ref<Set<string>>(new Set())
function toggleRelRow(uid: string) {
  const s = expandedRelRows.value
  if (s.has(uid)) { s.delete(uid); expandedRelRows.value = new Set(s); return }
  s.add(uid)
  expandedRelRows.value = new Set(s)
  // 展开时按已有配置回填下拉候选项（不清空已选值）
  const c = columns.find((x) => x.__uid === uid)
  if (!c) return
  const o = relOpts(uid)
  if (c.refSchema) {
    listTables(c.refSchema).then(({ data }) => {
      o.tables = (data.result ?? data.data ?? []).map((x: { tableName: string; comment: string | null }) => ({
        label: x.comment ? `${x.tableName}（${x.comment}）` : x.tableName, value: x.tableName,
      }))
    }).catch(() => {})
  }
  if (c.refTable) {
    getTableDetail(c.refSchema || 'public', c.refTable).then(({ data }) => {
      const detail = data.result ?? data.data
      o.fields = ((detail?.columns ?? []) as Array<{ name: string; comment: string | null }>).map((f) => ({
        label: f.comment ? `${f.name}（${f.comment}）` : f.name, value: f.name,
      }))
    }).catch(() => {})
  }
}
/** 清除关联配置 */
function clearRel(c: ColumnRow) {
  c.refSchema = ''; c.refTable = ''; c.refKey = ''; c.refDisplay = ''
}

// ============ 列表显示样式 ============
const displayStyles = [
  { value: 'text', label: '纯文本' },
  { value: 'tag', label: '标签(Tag)' },
  { value: 'dot', label: '状态点' },
  { value: 'link', label: '链接' },
]
const alignOptions = [
  { value: 'left', label: '左对齐' }, { value: 'center', label: '居中' }, { value: 'right', label: '右对齐' },
]
const tagColors = ['default', 'blue', 'green', 'orange', 'red', 'pink', 'purple', 'cyan', 'gold', 'lime']
interface StyleMap { value: string; text: string; color: string }
// 展开了显示样式配置的行（按 __uid）
const expandedStyleRows = ref<Set<string>>(new Set())
function toggleStyleRow(uid: string) {
  const s = expandedStyleRows.value
  if (s.has(uid)) s.delete(uid); else s.add(uid)
  expandedStyleRows.value = new Set(s)
}
// 值映射编辑态：uid -> [{value,text,color}]，提交时序列化进 styleConfig，加载时反序列化
const styleMap = reactive<Record<string, StyleMap[]>>({})
function ensureStyleMap(uid: string): StyleMap[] {
  if (!styleMap[uid]) styleMap[uid] = []
  return styleMap[uid]
}
function addStyleMap(uid: string) { ensureStyleMap(uid).push({ value: '', text: '', color: 'default' }) }
function removeStyleMap(uid: string, i: number) { ensureStyleMap(uid).splice(i, 1) }

/** 该源列是否已有对应的虚拟关联名称列 */
function hasVirtualRefCol(c: ColumnRow): boolean {
  const name = `${c.columnName}__label`
  return columns.some((x) => x.virtual && x.refColumn === c.columnName && x.columnName === name)
}
/** 为源列添加一个独立的「关联名称」虚拟列（数据表里显示关联表字段的值） */
function addVirtualRefCol(c: ColumnRow) {
  const src = c.columnName
  if (!src || hasVirtualRefCol(c)) return
  const vc: ColumnRow = {
    __uid: nextColumnUid(),
    columnName: `${src}__label`,
    label: `${c.label || src}名称`,
    renderType: 'text',
    width: 160,
    visible: true,
    editable: false,
    required: false,
    formWidget: 'input',
    validateRule: '',
    formMaxLength: null,
    valueGenerate: 'manual',
    virtual: true,
    refColumn: src,
  }
  const idx = columns.indexOf(c)
  columns.splice(idx + 1, 0, vc)
}

const renderTypes = [
  { value: 'text', label: '文本' }, { value: 'number', label: '数字' },
  { value: 'date', label: '日期' }, { value: 'datetime', label: '日期时间' },
  { value: 'image', label: '图片' }, { value: 'tag', label: '标签' },
]
const widgets = [
  { value: 'input', label: '输入框' }, { value: 'select', label: '字典下拉' },
  { value: 'date', label: '日期' }, { value: 'date-range', label: '日期范围' },
]
const matchTypes = [
  { value: 'like', label: '模糊' }, { value: 'eq', label: '精确' },
  { value: 'gt', label: '大于' }, { value: 'gte', label: '大于等于' },
  { value: 'lt', label: '小于' }, { value: 'lte', label: '小于等于' }, { value: 'range', label: '范围' },
]
async function loadMeta() {
  try {
    const [{ data: s }, { data: d }, { data: vg }] = await Promise.all([
      listSchemas(), listDicts({ pageSize: 500 }), listValueGenerators(),
    ])
    schemaOptions.value = (s.result ?? s.data ?? []).map((x: { name: string }) => ({ label: x.name, value: x.name }))
    const dres = (d.result ?? d.data ?? {}) as { records?: { dictCode: string; dictName: string }[] }
    dictOptions.value = (dres.records ?? []).map((x) => ({ label: x.dictName, value: x.dictCode }))
    const vgList = (vg.result ?? vg.data) as Array<{ value: string; label: string; category?: string }> | undefined
    if (vgList?.length) valueGenerateOptions.value = vgList
    loadButtonActions()
    // 为每个字典拉取选项，供「值来源=字典」时的默认值下拉使用
    await Promise.all(dictOptions.value.map(async (d) => {
      try {
        const r = await fetchDictOptions(String(d.value), false)
        dictItemsCache[String(d.value)] = r.options.map((o) => ({ label: o.label, value: String(o.value) }))
      } catch { /* ignore */ }
    }))
  } catch { /* ignore，保留静态兜底 */ }
}

/** 供父组件在打开编辑时加载已有配置 */
async function loadByMenuId(menuId?: string) {
  activeTab.value = 'fields'
  Object.assign(config, { code: '', pkColumn: 'id', tableSchema: '', tableName: '', columns: [], queries: [] })
  columns.splice(0); queries.splice(0)
  expandedRelRows.value = new Set()
  expandedStyleRows.value = new Set()
  fieldOptions.value = []
  if (menuId) {
    const { data } = await getLogicConfigByMenuId(menuId)
    const cfg = data.result ?? data.data
    if (cfg?.menu) {
      Object.assign(config, {
        // 路径后缀是 code 真相源；父组件没传（异常兜底）时才用后端存值
        code: props.code || cfg.menu.code || '', pkColumn: cfg.menu.pkColumn || 'id',
        tableSchema: cfg.menu.tableSchema || '', tableName: cfg.menu.tableName || '',
      })
      loadButtons((cfg.menu as { buttons?: string } | undefined)?.buttons)
      columns.push(...(cfg.columns || []).map((c: LogicMenuColumn) => {
        const uid = nextColumnUid()
        const row: LogicMenuColumn & { __uid: string } = { ...c, __uid: uid }
        // 反序列化自定义选项 JSON 到编辑态
        if (row.valueGenerate === 'custom' && c.customOptions) {
          try { customOptsMap[uid] = JSON.parse(c.customOptions) } catch { customOptsMap[uid] = [] }
        }
        // 反序列化显示样式映射 JSON
        if (c.styleConfig) {
          try { styleMap[uid] = JSON.parse(c.styleConfig) } catch { styleMap[uid] = [] }
        }
        return row
      }))
      queries.push(...(cfg.queries || []).map((q: LogicMenuQuery) => ({ ...q, __uid: nextQueryUid() })))
      // 只加载表选项，不能调用 onSchemaChange（它会清空 tableName）
      if (config.tableSchema) await loadTableOptions()
      if (config.tableName) await loadFields()
    }
  }
}

/** 供父组件取走配置（校验 + 序列化） */
function getData(): DataConfig | null {
  if (!config.code?.trim()) { message.warning('请填写逻辑菜单的路径后缀（菜单基本信息里的「路径/链接」）'); activeTab.value = 'fields'; return null }
  if (!config.tableSchema || !config.tableName) { message.warning('请选择数据源 schema 和表'); activeTab.value = 'fields'; return null }
  return {
    code: config.code.trim(),
    pkColumn: config.pkColumn || 'id',
    tableSchema: config.tableSchema,
    tableName: config.tableName,
    buttons: serializeButtons(),
    columns: JSON.parse(JSON.stringify(columns)).map((c: ColumnRow, idx: number) => {
      const { __uid, ...rest } = c
      // 自定义选项：把编辑态数组序列化为 JSON 存入 customOptions
      if (c.valueGenerate === 'custom') rest.customOptions = JSON.stringify(ensureCustomOpts(c.__uid!))
      // 显示样式：序列化值映射 JSON
      rest.styleConfig = JSON.stringify(ensureStyleMap(c.__uid!))
      // 显示顺序：未填时按表字段顺序兜底
      rest.sortNo = c.sortNo ?? (idx + 1)
      // 统一值来源：确保 valueGenerate 有值，兼容旧空值
      rest.valueGenerate = c.valueGenerate || 'manual'
      return rest
    }),
    queries: JSON.parse(JSON.stringify(queries)).map(({ __uid, ...rest }: QueryRow) => rest),
  }
}

/** 仅按当前 schema 加载表下拉选项，不改动 tableName */
async function loadTableOptions() {
  tableOptions.value = []
  if (!config.tableSchema) return
  const { data } = await listTables(config.tableSchema)
  tableOptions.value = (data.result ?? data.data ?? []).map((x: { tableName: string; comment: string | null }) => ({ label: x.comment ? `${x.tableName}（${x.comment}）` : x.tableName, value: x.tableName }))
}

/** 用户手动切换 schema：清空已选表并重新加载表选项 */
async function onSchemaChange() {
  config.tableName = ''
  fieldOptions.value = []
  await loadTableOptions()
}
async function onTableChange() {
  // 用户主动切换表：旧字段配置不再适用，清空后按新表全部字段重建
  columns.splice(0)
  await loadFields(true)
}

/** 依据数据库类型推断默认渲染类型与表单组件 */
function inferRender(dataType?: string | null): { renderType: string; formWidget: string } {
  const t = (dataType || '').toLowerCase()
  if (['int2', 'int4', 'int8', 'smallint', 'integer', 'bigint', 'numeric'].includes(t)) return { renderType: 'number', formWidget: 'number' }
  if (t === 'date') return { renderType: 'date', formWidget: 'date' }
  if (['timestamp', 'timestamptz'].includes(t)) return { renderType: 'datetime', formWidget: 'datetime' }
  if (t === 'bool' || t === 'boolean') return { renderType: 'text', formWidget: 'switch' }
  return { renderType: 'text', formWidget: 'input' }
}

/**
 * 把表的所有字段同步到“显示列”配置：
 * - rebuild=true（切换表）：清空并按全部字段重建
 * - rebuild=false（编辑加载）：保留已有配置，只补充表中新增但尚未配置的字段
 * 所有字段默认“不显示”（visible=false），由用户自行勾选。
 */
function syncColumnsFromTable(cols: Array<{ name: string; comment: string | null; dataType?: string; maxLength: number | null; precision: number | null }>, rebuild: boolean) {
  if (rebuild) columns.splice(0)
  const existing = new Set(columns.map((c) => c.columnName))
  cols.forEach((f, idx) => {
    if (existing.has(f.name)) return
    const inferred = inferRender(f.dataType)
    columns.push({
      __uid: nextColumnUid(),
      columnName: f.name,
      label: f.comment || f.name,
      renderType: inferred.renderType,
      formWidget: inferred.formWidget,
      width: 120,
      visible: false,
      sortNo: idx + 1,
      editable: false,
      required: false,
      validateRule: '',
      formMaxLength: f.maxLength ?? f.precision ?? null,
      valueGenerate: 'manual',
    } as ColumnRow)
  })
}

async function loadFields(rebuild = false) {
  fieldOptions.value = []
  if (!config.tableName) return
  const { data } = await getTableDetail(config.tableSchema, config.tableName)
  const detail = data.result ?? data.data
  const cols = (detail?.columns ?? []) as Array<{ name: string; comment: string | null; dataType?: string; maxLength: number | null; precision: number | null }>
  fieldOptions.value = cols.map((c) => ({ label: c.comment ? `${c.name}（${c.comment}）` : c.name, value: c.name }))
  // 记录每个数据库字段的长度，供表单最大长度自动带入
  const lenMap: Record<string, number | null> = {}
  for (const c of cols) lenMap[c.name] = c.maxLength ?? c.precision ?? null
  fieldLenMap.value = lenMap
  // 自动列出表里所有字段，默认不勾选显示
  syncColumnsFromTable(cols, rebuild)
}
function addColumn() { columns.push({ __uid: nextColumnUid(), columnName: '', label: '', renderType: 'text', width: 120, visible: true, sortNo: columns.length + 1, editable: false, required: false, formWidget: 'input', validateRule: '', formMaxLength: null, valueGenerate: 'manual' } as ColumnRow) }

/** 选择列字段时：自动把数据库字段长度带入表单最大长度 */
function onColumnFieldChange(c: ColumnRow) {
  c.formMaxLength = fieldLenMap.value[c.columnName] ?? null
}
function addQuery() { queries.push({ __uid: nextQueryUid(), columnName: '', label: '', widget: 'input', matchType: 'like' } as QueryRow) }
// 由父组件传入当前菜单 ID；组件挂载/ID 变化时自行加载已有配置，
// 避免依赖父组件 nextTick 取 ref 的时机（destroy-on-close 的 Modal 挂载是延迟的）。
const props = defineProps<{ menuId?: string; code?: string }>()
// 菜单编码（路径后缀）由父组件在菜单基本信息里维护，同步进配置用于保存
watch(() => props.code, (v) => { if (v != null) config.code = v }, { immediate: true })
// 先加载 schema/字典选项，再按 menuId 加载配置（watch immediate 会立即触发一次）
loadMeta()
watch(() => props.menuId, (id) => { loadByMenuId(id) }, { immediate: true })

defineExpose({ loadByMenuId, getData })
</script>

<style scoped>
/* Tab 内容区内部滚动（弹窗外层固定不滚），各配置块高度一致 */
.cfg-tabs :deep(.ant-tabs-content-holder) { max-height: 52vh; overflow-y: auto; padding-right: 6px; }
.cfg-tabs :deep(.ant-tabs-content) { min-height: 300px; }
.cfg-tabs :deep(.ant-tabs-bar) { margin-bottom: 12px; }
.cfg-form { padding-top: 4px; }
.cfg-tip { margin-top: 8px; }
.cfg-toolbar { display: flex; align-items: center; justify-content: space-between; margin-bottom: 12px; }
.cfg-row { display: flex; align-items: center; gap: 8px; margin-bottom: 10px; flex-wrap: wrap; }
/* 显示列：表头与每行控件用同一套 grid + 相同的内边距/边框，严格像素对齐 */
.cfg-col-head,
.cfg-row-grid {
  display: grid;
  grid-template-columns: 64px minmax(120px, 1.1fr) minmax(110px, 1fr) 104px 90px 48px 152px 168px;
  gap: 8px; align-items: center;
}
/* 数据行在 .cfg-col-item 内(padding8+border1)；表头补足相同偏移，保证列起点一致 */
.cfg-col-head {
  font-size: 12px; color: var(--app-muted); font-weight: 600;
  margin: 0 0 6px; padding: 0 8px;
  border: 1px solid transparent;
}
.cfg-row-grid > .ant-select,
.cfg-row-grid > .ant-input { width: 100% !important; }
.cfg-row-grid > .ant-input-number { width: 100% !important; }
.cfg-row-grid > .ant-checkbox-wrapper { white-space: nowrap; }
.cfg-source-form { padding: 4px 0 10px; border-bottom: 1px solid var(--app-line); margin-bottom: 12px; }
.cfg-add-bottom { margin-top: 4px; }
.virtual-tag { white-space: nowrap; margin: 0; }
.cfg-col-item { border: 1px solid var(--app-line); border-radius: 8px; padding: 8px; margin-bottom: 10px; }
.cfg-col-item .cfg-row { margin-bottom: 0; }
/* 操作区固定宽度、按钮不换行挤压 */
.cfg-col-item .cfg-row-actions { display: flex; gap: 2px; white-space: nowrap; justify-content: flex-end; }
.cfg-form-config { display: flex; align-items: center; gap: 8px; flex-wrap: wrap; margin-top: 8px; padding: 8px 10px; background: var(--app-primary-soft, #eff6ff); border-radius: 6px; }
.cfg-form-label { font-size: 12px; color: var(--app-muted); font-weight: 600; }
.btn-cfg-row { display: flex; align-items: center; gap: 10px; margin-bottom: 8px; }
.btn-cfg-name { width: 70px; color: var(--app-ink); font-weight: 600; }
.btn-group-hint { font-size: 12px; color: var(--app-muted); margin: -4px 0 8px; }
.custom-btn-card { border: 1px dashed var(--app-line); border-radius: 6px; padding: 8px 10px; margin-bottom: 8px; }
.param-row { padding-left: 8px; }
.style-config { flex-wrap: wrap; }
.style-map-editor { width: 100%; padding: 8px; border: 1px dashed var(--app-line); border-radius: 6px; margin-top: 6px; }
.style-map-head, .style-map-row { display: grid; grid-template-columns: 1fr 1.3fr 120px 32px; gap: 8px; align-items: center; }
.style-map-head { font-size: 12px; color: var(--app-muted); margin-bottom: 6px; }
.style-map-row { margin-bottom: 6px; }
.opt-editor { width: 100%; padding: 8px; border: 1px dashed var(--app-line); border-radius: 6px; margin: 6px 0; }
.opt-head { display: grid; grid-template-columns: 1fr 1fr 32px; gap: 6px; font-size: 12px; color: var(--app-muted); margin-bottom: 6px; }
.opt-row { display: grid; grid-template-columns: 1fr 1fr 32px; gap: 6px; align-items: center; margin-bottom: 6px; }
.drag-handle { cursor: grab; color: var(--app-muted); display: inline-flex; align-items: center; }
.drag-handle:active { cursor: grabbing; }
.cfg-ghost { opacity: 0.4; background: var(--app-primary-soft); border-radius: 6px; }
.cfg-row-actions { display: inline-flex; align-items: center; gap: 2px; margin-left: auto; }
.dim { color: var(--app-muted); font-size: 13px; }
.empty-hint { color: var(--app-muted); padding: 20px; text-align: center; border: 1px dashed var(--app-line); border-radius: 8px; }
.relation-card { border: 1px solid var(--app-line); border-radius: 8px; padding: 12px; margin-bottom: 12px; }
</style>
