import request, { type ApiResult } from '@/utils/request'

/** 数据配置里的菜单引用体（本体信息在 sys_permission，这里只带关联与数据源） */
export interface LogicMenu {
  id?: string
  menuId?: string
  code: string
  tableSchema: string
  tableName: string
  pkColumn: string
  status?: number
  /** 按钮配置JSON：{ query:{visible,label}, reset:{...}, add:{visible,label,position}, batchDelete:{...} } */
  buttons?: string
}

export interface LogicMenuColumn {
  id?: string
  menuId?: string
  columnName: string
  label: string
  width?: number
  align?: string
  headerAlign?: string
  displayStyle?: string
  styleConfig?: string
  renderType: string
  dictCode?: string
  refSchema?: string
  refTable?: string
  refKey?: string
  refDisplay?: string
  virtual?: boolean
  refColumn?: string
  editable?: boolean
  required?: boolean
  formWidget?: string
  validateRule?: string
  formMaxLength?: number | null
  valueGenerate?: string
  customOptions?: string
  defaultValue?: string
  visible?: boolean
  sortNo?: number
}

export interface LogicMenuQuery {
  id?: string
  menuId?: string
  columnName: string
  label: string
  widget: string
  matchType: string
  dictCode?: string
  sortNo?: number
}

export interface LogicMenuConfig {
  menu: LogicMenu
  columns: LogicMenuColumn[]
  queries: LogicMenuQuery[]
}

/** 按菜单本体ID取数据配置（菜单管理页编辑 logic 菜单时用；null 表示尚未配置） */
export function getLogicConfigByMenuId(menuId: string) {
  return request.get<ApiResult<LogicMenuConfig | null>>('/sys/logicMenu/configByMenuId', { params: { menuId } })
}

/** 保存数据配置（菜单管理页保存 logic 菜单时联动调用） */
export function saveLogicConfigByMenuId(data: LogicMenuConfig) {
  return request.post<ApiResult>('/sys/logicMenu/configByMenuId', data)
}

/** 值来源列表（后端插件注册表，配置下拉动态拉取；category=system 自动生成 / user 用户填写） */
/** 按钮动作插件元数据（供配置下拉与参数表单动态渲染） */
export interface ButtonActionOption {
  value: string
  label: string
  scope: string
  params?: Array<{
    name: string; label: string; type: string; required: boolean;
    placeholder?: string; options?: Array<{ value: string; label: string }>
  }>
}

/** 自定义按钮动作插件列表（供配置界面动态拉取） */
export function listButtonActions() {
  return request.get<ApiResult<ButtonActionOption[]>>('/sys/logicMenu/buttonActions')
}

export function listValueGenerators() {
  return request.get<ApiResult<Array<{ value: string; label: string; category: string }>>>('/sys/logicMenu/valueGenerators')
}

export function getPublicSource() {
  return request.get<ApiResult<{ enabled: boolean; canToggle: boolean }>>('/sys/logicMenu/publicSource')
}

export function togglePublicSource(enabled: boolean) {
  return request.put<ApiResult>('/sys/logicMenu/publicSource', null, { params: { enabled } })
}
