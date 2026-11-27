import request, { type ApiResult } from '@/utils/request'

export interface UploadResult {
  url?: string
  fileName?: string
  originalName?: string
}

export function uploadFile(file: File) {
  const form = new FormData()
  form.append('file', file)
  return request.post<ApiResult<UploadResult>>('/sys/common/upload', form, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })
}
