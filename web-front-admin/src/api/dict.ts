import request, { type ApiResult } from '@/utils/request'

export interface DictQuery {
  pageNo?: number
  pageSize?: number
  dictName?: string
  dictCode?: string
  [key: string]: unknown
}

export function listDicts(params?: DictQuery) {
  return request.get<ApiResult>('/sys/dict/list', { params })
}

export function createDict(data: Record<string, unknown>) {
  return request.post<ApiResult>('/sys/dict/add', data)
}

export function updateDict(data: Record<string, unknown>) {
  return request.put<ApiResult>('/sys/dict/edit', data)
}

export function deleteDict(id: string) {
  return request.delete<ApiResult>('/sys/dict/delete', { params: { id } })
}

export function changeDictStatus(id: string, status: number) {
  return request.put<ApiResult>('/sys/dict/changeStatus', null, { params: { id, status } })
}

export function listDictItems(params?: { dictId?: string; pageNo?: number; pageSize?: number }) {
  return request.get<ApiResult>('/sys/dictItem/list', { params })
}

export function createDictItem(data: Record<string, unknown>) {
  return request.post<ApiResult>('/sys/dictItem/add', data)
}

export function updateDictItem(data: Record<string, unknown>) {
  return request.put<ApiResult>('/sys/dictItem/edit', data)
}

export function deleteDictItem(id: string) {
  return request.delete<ApiResult>('/sys/dictItem/delete', { params: { id } })
}

export function changeItemStatus(id: string, status: number) {
  return request.put<ApiResult>('/sys/dictItem/changeStatus', null, { params: { id, status } })
}

export function getDictItems(dictCode: string) {
  return request.get<ApiResult>(`/sys/dict/getDictItems/${dictCode}`)
}
