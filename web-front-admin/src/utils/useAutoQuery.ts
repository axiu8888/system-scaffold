import { isRef, watch, type Ref } from 'vue'

type QuerySource = object | Ref<unknown> | (() => unknown)

/**
 * 查询条件双向绑定 + 输入后实时自动查询。
 *
 * 约定：
 * - 查询表单统一使用 v-model 双向绑定查询对象；
 * - 本 hook 监听查询条件变化，防抖后自动触发查询，无需点击「查询」按钮；
 * - 返回的 trigger 供「重置」等需要立即主动查询的场景复用，与 watch 共享同一防抖计时器，避免重复请求；
 * - 翻页、Tab 切换等非条件变化场景请直接调用加载函数，不经过本 hook。
 *
 * @param source 查询条件（reactive 对象、ref 或 getter），reactive 对象按深度监听
 * @param search 实际执行查询的函数（通常负责重置页码并请求数据）
 * @param delay 防抖毫秒数，默认 300ms
 * @returns 手动触发查询的防抖函数
 */
export function useAutoQuery(
  source: QuerySource,
  search: () => void,
  delay = 300,
): () => void {
  let timer: ReturnType<typeof setTimeout> | undefined

  const trigger = () => {
    if (timer !== undefined) clearTimeout(timer)
    timer = setTimeout(() => {
      timer = undefined
      search()
    }, delay)
  }

  if (isRef(source) || typeof source === 'function') {
    watch(source, trigger)
  } else {
    // reactive 对象：用 getter 包裹并深度监听，覆盖输入框、下拉框等所有字段
    watch(() => source, trigger, { deep: true })
  }

  return trigger
}
