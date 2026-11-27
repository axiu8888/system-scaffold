import request, { type ApiResult } from '@/utils/request'

export interface LoginParams {
  username: string
  password: string
  targetApp?: string
  captcha?: string
  checkKey?: string
  targetOrg?: string
}

export interface MenuNode {
  id?: string
  name?: string
  path?: string
  component?: string
  redirect?: string
  url?: string
  meta?: {
    title?: string
    icon?: string
    keepAlive?: boolean
    hidden?: boolean
    /** 元素类型：0 一级菜单，1 子菜单，2 按钮，3 页面内 Tab */
    elementType?: string
    targetApp?: string
    perms?: string
    [key: string]: unknown
  }
  children?: MenuNode[]
  internalOrExternal?: boolean
  [key: string]: unknown
}

export interface AuthItem {
  action?: string
  type?: string | number
  describe?: string
  status?: string | number
  [key: string]: unknown
}

export interface UserPermissionResult {
  menu?: MenuNode[]
  auth?: Array<AuthItem | string>
  allAuth?: Array<AuthItem | string>
}

export function login(data: LoginParams) {
  return request.post<ApiResult>('/sys/login', data)
}

export function getUserInfo() {
  return request.get<ApiResult>('/sys/user/getUserInfo')
}

export function logout() {
  return request.post<ApiResult>('/sys/logout')
}

export function getUserPermissionByToken() {
  return request.get<ApiResult<UserPermissionResult>>('/sys/permission/getUserPermissionByToken')
}

export function loginConfig() {
  return request.get<ApiResult>('/sys/login/config')
}
