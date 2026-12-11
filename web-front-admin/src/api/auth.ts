import request, { type ApiResult } from '@/utils/request'

export interface LoginParams {
  username: string
  password: string
  captcha?: string
  checkKey?: string
  targetApp?: string
  targetOrg?: string
}

export interface LoginResult {
  token?: string
  userInfo?: Record<string, unknown>
  [key: string]: unknown
}

export interface UserPermissionResult {
  menu?: MenuNode[]
  auth?: Array<AuthItem | string>
  allAuth?: Array<AuthItem | string>
}

export interface MenuNode {
  id?: string
  name?: string
  path?: string
  component?: string
  redirect?: string
  meta?: {
    title?: string
    icon?: string
    keepAlive?: boolean
    hidden?: boolean
    alwaysShow?: boolean
    [key: string]: unknown
  }
  children?: MenuNode[]
  route?: string
  [key: string]: unknown
}

export interface AuthItem {
  action?: string
  type?: string | number
  describe?: string
  status?: string | number
  [key: string]: unknown
}

export function login(data: LoginParams) {
  return request.post<ApiResult<LoginResult>>('/sys/login', data)
}

export function logout() {
  return request.post<ApiResult>('/sys/logout')
}

export function getUserInfo() {
  return request.get<ApiResult>('/sys/user/getUserInfo')
}

export function getUserPermissionByToken() {
  return request.get<ApiResult<UserPermissionResult>>('/sys/permission/getUserPermissionByToken')
}

export function getCaptcha(checkKey: string | number) {
  return request.get<ApiResult>(`/sys/randomImage/${checkKey}`)
}

export function loginConfig() {
  return request.get<ApiResult>('/sys/login/config')
}
