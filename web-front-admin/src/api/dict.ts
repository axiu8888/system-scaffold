import request, { type ApiResult } from '@/utils/request'

export interface DictQuery {
  pageNo?: number
  pageSize?: number
  dictName?: string
  dictCode?: string
  [key: string]: unknown
}

export interface DictItem {
  id?: string
  dictId?: string
  itemText?: string
  itemValue?: string
  sortOrder?: number
  status?: number
  /** 归属机构：空表示公共项（仅管理员可改），非空为本机构私有项 */
  orgId?: string | null
}

/** 字典项查询结果：字典项列表 + 该字典的默认项信息 */
export interface DictItemsResult {
  items?: DictItem[]
  useDefault?: boolean
  defaultItemId?: string | null
  defaultValue?: string | null
  defaultText?: string | null
}

export interface DictOption {
  label: string
  value: string | number
}

export function listDicts(params?: DictQuery) {
  return request.get<ApiResult>('/sys/dict/list', { params })
}

/** 当前用户是否可维护公共字典项（超管或系统管理员角色） */
export function canManagePublicDict() {
  return request.get<ApiResult<boolean>>('/sys/dict/canManagePublic')
}

export function createDict(data: Record<string, unknown>) {
  return request.post<ApiResult>('/sys/dict/add', data)
}

export function updateDict(data: Record<string, unknown>) {
  return request.put<ApiResult>('/sys/dict/edit', data)
}

export function deleteDict(id: string) {
  return request.delete<ApiResult>('/sys/dict/delete', { params: { id } })
}

export function changeDictStatus(id: string, status: number) {
  return request.put<ApiResult>('/sys/dict/changeStatus', null, { params: { id, status } })
}

/** 设置默认项并开关「启用默认项」；defaultItemId 为空表示只切开关 */
export function setDictDefault(params: {
  dictId: string
  defaultItemId?: string
  useDefault?: boolean
}) {
  return request.put<ApiResult>('/sys/dict/setDefault', null, { params })
}

export function listDictItems(params?: { dictId?: string; pageNo?: number; pageSize?: number }) {
  return request.get<ApiResult>('/sys/dictItem/list', { params })
}

export function createDictItem(data: Record<string, unknown>) {
  return request.post<ApiResult>('/sys/dictItem/add', data)
}

export function updateDictItem(data: Record<string, unknown>) {
  return request.put<ApiResult>('/sys/dictItem/edit', data)
}

export function deleteDictItem(id: string) {
  return request.delete<ApiResult>('/sys/dictItem/delete', { params: { id } })
}

export function changeItemStatus(id: string, status: number) {
  return request.put<ApiResult>('/sys/dictItem/changeStatus', null, { params: { id, status } })
}

export function getDictItems(dictCode: string) {
  return request.get<ApiResult<DictItemsResult>>(`/sys/dict/getDictItems/${dictCode}`)
}

/**
 * 拉取字典选项。
 *
 * 字典启用了「默认项」时，defaultValue 为该默认项的值；未启用则为空，
 * 由调用方决定表单要不要预填。
 */
export async function fetchDictOptions(
  dictCode: string,
  asNumber = true,
): Promise<{ options: DictOption[]; defaultValue?: string | number }> {
  const { data } = await getDictItems(dictCode)
  const payload = (data.result ?? data.data) as DictItemsResult | undefined
  const items = payload?.items ?? []
  const options: DictOption[] = items
    .map((i) => {
      const raw = i.itemValue ?? ''
      return {
        label: i.itemText || '',
        value: asNumber ? Number(raw) : raw,
      }
    })
    .filter((i) => i.label && (asNumber ? !Number.isNaN(i.value as number) : !!i.value))

  const raw = payload?.defaultValue
  const defaultValue =
    payload?.useDefault && raw !== undefined && raw !== null
      ? asNumber
        ? Number(raw)
        : raw
      : undefined
  return { options, defaultValue }
}
