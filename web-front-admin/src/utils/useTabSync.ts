import { computed, ref, watch, type Ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

export interface UseTabSyncOptions<T extends string> {
  /** 所有 Tab 的 key（顺序即默认可见顺序） */
  keys: readonly T[]
  /** 默认 Tab（URL 未指定或指定项不可见时使用） */
  defaultKey: T
  /** Tab key → 权限码映射；提供则按权限显隐，省略则全部可见 */
  perms?: Partial<Record<T, string>>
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
 * - 权限加载后若当前 Tab 不可见，自动落到第一个可见 Tab
 */
export function useTabSync<T extends string>(options: UseTabSyncOptions<T>): TabSyncResult<T> {
  const { keys, defaultKey, perms } = options
  const queryKey = options.queryKey ?? 'tab'

  const route = useRoute()
  const router = useRouter()
  const user = useUserStore()

  const canSee = (key: T): boolean => {
    const perm = perms?.[key]
    if (!perm) return true
    // 后端权限尚未加载时不隐藏任何 Tab，避免首屏空白
    if (!user.permissions.length) return true
    return user.hasAuth(perm)
  }

  const visibleKeys = computed<T[]>(() => keys.filter(canSee))

  const tabFromQuery = (): T => {
    const raw = route.query[queryKey]
    const candidate = Array.isArray(raw) ? raw[0] : raw
    if (candidate && (keys as readonly string[]).includes(candidate) && canSee(candidate as T)) {
      return candidate as T
    }
    return visibleKeys.value[0] || defaultKey
  }

  const activeTab = ref<T>(tabFromQuery()) as Ref<T>

  watch(
    visibleKeys,
    (list) => {
      if (list.length && !list.includes(activeTab.value)) activeTab.value = list[0]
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
