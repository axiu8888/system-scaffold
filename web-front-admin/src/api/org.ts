import request, { type ApiResult } from '@/utils/request'

export interface OrgQuery {
  orgName?: string
  orgCode?: string
  [key: string]: unknown
}

export function listOrgs(params?: OrgQuery) {
  return request.get<ApiResult>('/sys/org/list', { params })
}

export function listOrgTree(params?: OrgQuery) {
  return request.get<ApiResult>('/sys/org/queryTreeList', { params })
}

export function getOrg(id: string) {
  return request.get<ApiResult>('/sys/org/queryById', { params: { id } })
}

export function createOrg(data: Record<string, unknown>) {
  return request.post<ApiResult>('/sys/org/add', data)
}

export function updateOrg(data: Record<string, unknown>) {
  return request.put<ApiResult>('/sys/org/edit', data)
}

export function deleteOrg(id: string) {
  return request.delete<ApiResult>('/sys/org/delete', { params: { id } })
}
