import request, { type ApiResult } from '@/utils/request'

export interface LogQuery {
  pageNo?: number
  pageSize?: number
  /** oper 操作日志，login 登录日志，留空查全部 */
  logType?: string
  keyword?: string
  businessType?: string
  status?: number
  beginTime?: string
  endTime?: string
  [key: string]: unknown
}

export interface AuditLogRow {
  id?: string
  logType?: string
  title?: string
  businessType?: string
  method?: string
  requestMethod?: string
  requestUrl?: string
  requestParam?: string
  responseBody?: string
  status?: number
  errorMsg?: string
  costTime?: number
  userId?: string
  username?: string
  realName?: string
  orgId?: string
  ip?: string
  location?: string
  browser?: string
  os?: string
  userAgent?: string
  msg?: string
  traceId?: string
  createTime?: string
}

export function listAuditLogs(params?: LogQuery) {
  return request.get<ApiResult>('/sys/log/list', { params })
}

export function getAuditLog(id: string) {
  return request.get<ApiResult>(`/sys/log/${id}`)
}

export function removeAuditLogs(ids: string[]) {
  return request.delete<ApiResult>('/sys/log', { params: { ids: ids.join(',') } })
}

export function cleanAuditLogs(logType?: string) {
  return request.delete<ApiResult>('/sys/log/clean', { params: { logType } })
}
