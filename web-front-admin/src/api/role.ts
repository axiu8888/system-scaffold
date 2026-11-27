import request, { type ApiResult } from '@/utils/request'

export interface RoleQuery {
  pageNo?: number
  pageSize?: number
  roleName?: string
  roleCode?: string
  [key: string]: unknown
}

export function listRoles(params?: RoleQuery) {
  return request.get<ApiResult>('/sys/role/list', { params })
}

export function getRole(id: string) {
  return request.get<ApiResult>('/sys/role/queryById', { params: { id } })
}

export function createRole(data: Record<string, unknown>) {
  return request.post<ApiResult>('/sys/role/add', data)
}

export function updateRole(data: Record<string, unknown>) {
  return request.put<ApiResult>('/sys/role/edit', data)
}

export function deleteRole(id: string) {
  return request.delete<ApiResult>('/sys/role/delete', { params: { id } })
}

export function deleteRolesBatch(ids: string) {
  return request.delete<ApiResult>('/sys/role/deleteBatch', { params: { ids } })
}
