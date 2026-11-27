import request, { type ApiResult } from '@/utils/request'

export interface RecycleQuery {
  pageNo?: number
  pageSize?: number
  tableName?: string
  orgId?: string
  [key: string]: unknown
}

export function listRecycle(params?: RecycleQuery) {
  return request.get<ApiResult>('/sys/recycle/list', { params })
}

export function restoreRecycle(data: { ids?: string[]; cascadeGroup?: string }) {
  return request.post<ApiResult>('/sys/recycle/restore', data)
}

export function purgeRecycle(data: { ids?: string[] }) {
  return request.delete<ApiResult>('/sys/recycle/purge', { data })
}

export function listArchive(params?: RecycleQuery) {
  return request.get<ApiResult>('/sys/recycle/archive/list', { params })
}

export function restoreArchive(data: { ids?: string[] }) {
  return request.post<ApiResult>('/sys/recycle/archive/restore', data)
}
