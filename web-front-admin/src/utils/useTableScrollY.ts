import { onBeforeUnmount, onMounted, ref } from 'vue'

/**
 * 计算列表表格可用的固定高度，用于 a-table 的 scroll.y：
 * 表头固定，只有数据行滚动，避免整页/整块布局滚动导致表头被滚走。
 *
 * 计算基准：视口高度 - 顶栏 - 内容区 margin/padding - 工具栏 - 分页 - 余量。
 * 不同页面工具栏高度不同，可用 extraOffset 再减一点。
 */
export function useTableScrollY(extraOffset = 0) {
  const scrollY = ref(360)

  const calc = () => {
    const viewport = window.innerHeight
    // 顶栏 56 + 内容区上下 margin 32 + 内容区 padding 40 + 工具栏约 52 + 分页约 56 + 安全余量 24
    const reserved = 56 + 32 + 40 + 52 + 56 + 24 + extraOffset
    scrollY.value = Math.max(180, viewport - reserved)
  }

  onMounted(() => {
    calc()
    window.addEventListener('resize', calc)
  })
  onBeforeUnmount(() => {
    window.removeEventListener('resize', calc)
  })

  return { scrollY }
}
