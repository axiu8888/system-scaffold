import request, { type ApiResult } from '@/utils/request'

export interface PermissionQuery {
  name?: string
  [key: string]: unknown
}

export function listPermissions(params?: PermissionQuery) {
  return request.get<ApiResult>('/sys/permission/list', { params })
}

export function listPermissionTree(params?: PermissionQuery) {
  return request.get<ApiResult>('/sys/permission/queryTreeList', { params })
}

export function getPermission(id: string) {
  return request.get<ApiResult>('/sys/permission/queryById', { params: { id } })
}

export function createPermission(data: Record<string, unknown>) {
  return request.post<ApiResult>('/sys/permission/add', data)
}

export function updatePermission(data: Record<string, unknown>) {
  return request.put<ApiResult>('/sys/permission/edit', data)
}

export function deletePermission(id: string) {
  return request.delete<ApiResult>('/sys/permission/delete', { params: { id } })
}
