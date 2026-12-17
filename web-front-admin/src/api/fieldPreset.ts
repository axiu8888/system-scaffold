import request, { type ApiResult } from '@/utils/request'

/** 预设字段配置（管理页用） */
export interface FieldPresetItem {
  id?: string
  columnName: string
  dataType: string
  length?: number | null
  precision?: number | null
  scale?: number | null
  nullable?: boolean
  defaultValue?: string | null
  comment?: string
  defaultSelected?: boolean
  sortNo?: number
  status?: number
  createTime?: string
}

/** 建表弹窗用的精简预设字段 */
export interface EnabledPreset {
  columnName: string
  dataType: string
  length?: number | null
  precision?: number | null
  scale?: number | null
  nullable: boolean
  defaultValue?: string | null
  comment?: string
  defaultSelected: boolean
}

export function listFieldPresets(params?: { pageNo?: number; pageSize?: number; keyword?: string }) {
  return request.get<ApiResult>('/sys/table-field-preset/list', { params })
}

export function listEnabledPresets() {
  return request.get<ApiResult<EnabledPreset[]>>('/sys/table-field-preset/enabled')
}

export function createFieldPreset(data: FieldPresetItem) {
  return request.post<ApiResult>('/sys/table-field-preset/add', data)
}

export function updateFieldPreset(data: FieldPresetItem) {
  return request.put<ApiResult>('/sys/table-field-preset/edit', data)
}

export function deleteFieldPreset(id: string) {
  return request.delete<ApiResult>('/sys/table-field-preset/delete', { params: { id } })
}

export function changePresetStatus(id: string, status: number) {
  return request.put<ApiResult>('/sys/table-field-preset/changeStatus', null, { params: { id, status } })
}
