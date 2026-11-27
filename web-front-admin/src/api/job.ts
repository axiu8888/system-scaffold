import request, { type ApiResult } from '@/utils/request'

export interface JobQuery {
  pageNo?: number
  pageSize?: number
  jobName?: string
  status?: string | number
  [key: string]: unknown
}

export function listJobs(params?: JobQuery) {
  return request.get<ApiResult>('/sys/job/list', { params })
}

export function getJob(id: string) {
  return request.get<ApiResult>('/sys/job/queryById', { params: { id } })
}

export function createJob(data: Record<string, unknown>) {
  return request.post<ApiResult>('/sys/job/add', data)
}

export function updateJob(data: Record<string, unknown>) {
  return request.put<ApiResult>('/sys/job/edit', data)
}

export function deleteJob(id: string) {
  return request.delete<ApiResult>('/sys/job/delete', { params: { id } })
}

export function changeJobStatus(id: string, status: number) {
  return request.put<ApiResult>('/sys/job/changeStatus', null, { params: { id, status } })
}

export function runJob(id: string) {
  return request.post<ApiResult>('/sys/job/run', null, { params: { id } })
}

export function listJobLogs(params?: { pageNo?: number; pageSize?: number; jobId?: string; status?: number }) {
  return request.get<ApiResult>('/sys/job/log/list', { params })
}

export function clearJobLogs(jobId?: string) {
  return request.delete<ApiResult>('/sys/job/log/clear', { params: { jobId } })
}
