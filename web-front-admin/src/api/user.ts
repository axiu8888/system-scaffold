import request, { type ApiResult } from '@/utils/request'

export interface UserQuery {
  pageNo?: number
  pageSize?: number
  keyword?: string
  username?: string
  realname?: string
  orgId?: string
  [key: string]: unknown
}

export function listUsers(params?: UserQuery) {
  return request.get<ApiResult>('/sys/user/list', { params })
}

export function getUser(id: string) {
  return request.get<ApiResult>('/sys/user/queryById', { params: { id } })
}

export function createUser(data: Record<string, unknown>) {
  return request.post<ApiResult>('/sys/user/add', data)
}

export function updateUser(data: Record<string, unknown>) {
  return request.put<ApiResult>('/sys/user/edit', data)
}

export function deleteUser(id: string) {
  return request.delete<ApiResult>('/sys/user/delete', { params: { id } })
}

export function deleteUsersBatch(ids: string) {
  return request.delete<ApiResult>('/sys/user/deleteBatch', { params: { ids } })
}
