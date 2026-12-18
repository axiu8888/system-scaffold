import request, { type ApiResult } from '@/utils/request'

export interface DictOption {
  label: string
  value: string | number
}

interface DictItem {
  itemText?: string
  itemValue?: string
}
interface DictItemsResult {
  items?: DictItem[]
}

/** 按字典编码取下拉选项（默认项开关不影响这里，只取选项列表） */
export async function fetchDictOptions(
  dictCode: string,
  asNumber = true,
): Promise<{ options: DictOption[] }> {
  const { data } = await request.get<ApiResult<DictItemsResult>>('/sys/dict/getDictItems/' + encodeURIComponent(dictCode))
  const payload = data.result ?? data.data
  const items = payload?.items ?? []
  const options = items.map((i) => {
    const raw = i.itemValue ?? ''
    return { label: i.itemText || '', value: asNumber ? Number(raw) : raw }
  })
  return { options }
}
