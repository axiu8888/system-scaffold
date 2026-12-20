import { computed, ref, watch, toValue, type Ref, type MaybeRefOrGetter } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

export interface UseTabSyncOptions<T extends string> {
  /** 所有 Tab 的 key（顺序即默认可见顺序）；可传响应式 getter，适配异步加载的菜单数据 */
  keys: MaybeRefOrGetter<readonly T[]>
  /** 默认 Tab（URL 未指定或指定项不可见时使用）；可传 getter */
  defaultKey: MaybeRefOrGetter<T>
  /** Tab key → 权限码映射；可传 getter。未提供则按权限全部可见 */
  perms?: MaybeRefOrGetter<Partial<Record<T, string>>>
  /** URL query 参数名，默认 'tab' */
  queryKey?: string
}

export interface TabSyncResult<T extends string> {
  /** 当前激活的 Tab，可直接 v-model:activeKey */
  activeTab: Ref<T>
  /** 当前可见的 Tab key 列表 */
  visibleKeys: Ref<T[]>
  /** 判断某个 Tab 是否可见 */
  canSee: (key: T) => boolean
  /** Tab change 事件处理：更新 activeTab 并同步 URL */
  onTabChange: (key: string | number) => void
}

/**
 * 页面内 Tab 的通用同步逻辑：
 * - 按权限显隐（后端权限未加载时兜底全部可见，避免首屏空白）
 * - 从 URL ?tab=xxx 读取初始 Tab（命中且可见才采用）
 * - 切换 Tab 时 router.replace 同步 URL，便于复制地址直达
 * - 权限/菜单加载后若当前 Tab 不可见，自动落到第一个可见 Tab
 *
 * keys/defaultKey/perms 支持传 getter（MaybeRefOrGetter）：当 Tab 来自异步加载的数据
 * （如刷新后从菜单树读取的 Tab 容器），传 () => keys.value 即可在数据到位后自动刷新。
 */
export function useTabSync<T extends string>(options: UseTabSyncOptions<T>): TabSyncResult<T> {
  const queryKey = options.queryKey ?? 'tab'

  const route = useRoute()
  const router = useRouter()
  const user = useUserStore()

  const canSee = (key: T): boolean => {
    const perms = (toValue(options.perms) || {}) as Partial<Record<T, string>>
    const perm = perms[key]
    if (!perm) return true
    // 后端权限尚未加载时不隐藏任何 Tab，避免首屏空白
    if (!user.permissions.length) return true
    return user.hasAuth(perm)
  }

  // keys 改为响应式解包：异步菜单加载后（空数组 -> 有值）会自动重算
  const visibleKeys = computed<T[]>(() => toValue(options.keys).filter(canSee))

  const tabFromQuery = (): T => {
    const raw = route.query[queryKey]
    const candidate = Array.isArray(raw) ? raw[0] : raw
    const keys = toValue(options.keys) as readonly string[]
    if (candidate && keys.includes(candidate) && canSee(candidate as T)) {
      return candidate as T
    }
    return visibleKeys.value[0] || toValue(options.defaultKey)
  }

  const activeTab = ref<T>(tabFromQuery()) as Ref<T>

  // keys 异步到位（空 -> 有值）时：优先按 URL ?tab 重新定位，否则落到第一个可见 Tab。
  // 这样深链刷新（带 ?tab=xxx）在菜单数据加载后也能激活正确的 Tab。
  watch(
    visibleKeys,
    (list) => {
      if (!list.length) return
      const raw = route.query[queryKey]
      const candidate = Array.isArray(raw) ? raw[0] : raw
      if (candidate && list.includes(candidate as T)) {
        activeTab.value = candidate as T
      } else if (!list.includes(activeTab.value)) {
        activeTab.value = list[0]
      }
    },
    { immediate: true },
  )

  const onTabChange = (key: string | number) => {
    const k = String(key) as T
    activeTab.value = k
    router.replace({
      path: route.path,
      query: { ...route.query, [queryKey]: k },
    })
  }

  return { activeTab, visibleKeys, canSee, onTabChange }
}
