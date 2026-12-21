import request, { type ApiResult } from '@/utils/request'

export interface LogicButtonCfg {
  visible: boolean
  label: string
  position?: 'left' | 'right'
  /** 自定义按钮：插件动作 key（对应后端 ButtonActionRegistry） */
  action?: string
  /** 自定义按钮：插件参数（按插件 params 定义填写） */
  params?: Record<string, unknown>
  /** 自定义按钮：放置位置 toolbar/row/both */
  scope?: 'toolbar' | 'row' | 'both'
}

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
export type LogicButtons = Record<string, LogicButtonCfg>

export interface LogicMenuItem {
  id?: string
  name: string
  code: string
  tableSchema?: string
  tableName?: string
  pkColumn?: string
  targetApp: string
  path?: string
  buttons?: string
}

export interface ColCfg {
  id?: string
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
export interface QueryCfg {
  id?: string
  columnName: string
  label: string
  widget: string
  matchType: string
  dictCode?: string
}
export interface LogicConfig {
  menu: LogicMenuItem
  columns: ColCfg[]
  queries: QueryCfg[]
}

export interface DataPage {
  records: Array<Record<string, unknown>>
  total: number
  pageNo: number
  pageSize: number
}

export function getLogicConfigByCode(code: string) {
  return request.get<ApiResult<LogicConfig>>('/sys/logicMenu/configByCode', { params: { code } })
}
export function logicList(data: {
  code: string; pageNo: number; pageSize: number
  params?: Record<string, unknown>; orderColumn?: string; orderDirection?: string
}) {
  return request.post<ApiResult<DataPage>>('/sys/logicData/list', data)
}
export function logicGet(code: string, id: unknown) {
  return request.post<ApiResult<Record<string, unknown>>>('/sys/logicData/get', { code, id })
}
export function logicAdd(code: string, row: Record<string, unknown>) {
  return request.post<ApiResult>('/sys/logicData/add', { code, row })
}
export function logicEdit(code: string, row: Record<string, unknown>) {
  return request.put<ApiResult>('/sys/logicData/edit', { code, row })
}
export function logicDelete(code: string, id: unknown) {
  return request.delete<ApiResult>('/sys/logicData/delete', { data: { code, id } })
}
export function logicDeleteBatch(code: string, ids: unknown[]) {
  return request.delete<ApiResult>('/sys/logicData/deleteBatch', { data: { code, ids } })
}
export function logicRelationOptions(code: string, columnName: string) {
  return request.get<ApiResult<Array<{ key: unknown; label: unknown }>>>('/sys/logicData/relationOptions', { params: { code, columnName } })
}
