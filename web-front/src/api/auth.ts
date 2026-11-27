import request, { type ApiResult } from '@/utils/request'

export function login(data: { username: string; password: string }) {
  return request.post<ApiResult>('/sys/login', data)
}

export function getUserInfo() {
  return request.get<ApiResult>('/sys/user/getUserInfo')
}

export function logout() {
  return request.post<ApiResult>('/sys/logout')
}
