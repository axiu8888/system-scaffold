import request, { type ApiResult } from '@/utils/request'

export interface PatientQuery {
  pageNo?: number
  pageSize?: number
  patientType?: string
  keyword?: string
}

export function listPatients(params?: PatientQuery) {
  return request.get<ApiResult>('/sys/patient/list', { params })
}

export function getPatient(id: string) {
  return request.get<ApiResult>('/sys/patient/queryById', { params: { id } })
}

export function createPatient(data: Record<string, unknown>) {
  return request.post<ApiResult>('/sys/patient/add', data)
}

export function updatePatient(data: Record<string, unknown>) {
  return request.put<ApiResult>('/sys/patient/edit', data)
}

export function deletePatient(id: string) {
  return request.delete<ApiResult>('/sys/patient/delete', { params: { id } })
}

export function deletePatients(ids: string[]) {
  return request.delete<ApiResult>('/sys/patient/deleteBatch', { params: { ids: ids.join(',') } })
}
