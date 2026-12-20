import { h, type Component } from 'vue'
import * as AntIcons from '@ant-design/icons-vue'
import * as RemixIcons from '@remixicon/vue'
import { iconProvider, ICON_ALIASES, type IconProviderName } from '@/config/iconProvider'

/** 找不到图标时的兜底：跟随当前 provider（ant=AppstoreOutlined，remix=RiApps2Line） */
const FALLBACK_ICON = iconProvider.provider === 'remix' ? 'RiApps2Line' : 'AppstoreOutlined'

export type IconOption = { value: string; label: string; component: Component }

const SKIP = new Set([
  'default',
  'createFromIconfontCN',
  'getTwoToneColor',
  'setTwoToneColor',
  'IconProvider',
])

function isAntIcon(name: string, value: unknown): value is Component {
  if (SKIP.has(name)) return false
  if (typeof value !== 'object' && typeof value !== 'function') return false
  return /(Outlined|Filled|TwoTone)$/.test(name)
}

/** 当前图标库的所有组件表：名字 -> 组件 */
function libraryMap(provider: IconProviderName): Record<string, Component> {
  if (provider === 'remix') return RemixIcons as unknown as Record<string, Component>
  return AntIcons as unknown as Record<string, Component>
}

/** 当前图标库的“可选题”列表（供 IconPicker 展示） */
function buildAllIcons(provider: IconProviderName): IconOption[] {
  const lib = libraryMap(provider)
  return Object.keys(lib)
    .filter((name) =>
      provider === 'remix'
        ? /^Ri[A-Z].*(Line|Fill)$/.test(name)
        : isAntIcon(name, lib[name]))
    .sort((a, b) => a.localeCompare(b))
    .map((name) => ({
      value: name,
      label: name.replace(/^Ri/, '').replace(/(Outlined|Filled|TwoTone|Line|Fill)$/, ''),
      component: lib[name],
    }))
}

/**
 * 全部图标（跟随当前 provider）。
 * 注意：这是启动时快照；运行时切换 provider 需刷新页面（配置属于构建期/启动期）。
 */
export const allIcons: IconOption[] = buildAllIcons(iconProvider.provider)
/** 选择器默认展示：Ant 用 Outlined，Remix 用 Line（风格统一的线框） */
export const presetIcons: IconOption[] = allIcons.filter((i) =>
  iconProvider.provider === 'remix' ? i.value.endsWith('Line') : i.value.endsWith('Outlined'))

/** 名字直连表（当前库） */
const directMap: Record<string, Component> = {}
for (const item of allIcons) directMap[item.value] = item.component

/** 语义短名 -> 当前库组件（由 ICON_ALIASES 决定具体名字） */
function semanticComponent(semantic: string): Component | undefined {
  const pair = ICON_ALIASES[semantic.toLowerCase()]
  if (!pair) return undefined
  const target = pair[iconProvider.provider]
  return directMap[target]
}

export function isImageIcon(name?: string | null): boolean {
  if (!name) return false
  const key = name.trim()
  return (
    /^https?:\/\//i.test(key) ||
    key.startsWith('data:image/') ||
    key.startsWith('filedesk:') ||
    key.startsWith('/files/') ||
    key.startsWith('/api/files/')
  )
}

export function resolveIconSrc(name?: string | null): string {
  if (!name) return ''
  const key = name.trim()
  if (/^https?:\/\//i.test(key) || key.startsWith('data:image/')) return key
  if (key.startsWith('filedesk:')) return `/api/preview/icon/${encodeURIComponent(key.slice('filedesk:'.length))}`
  if (key.startsWith('/api/files/')) return key
  if (key.startsWith('/files/')) return `/api${key}`
  return key
}

/**
 * 把数据库中的图标名解析为组件（跟随当前 provider）。
 * 兼容：语义短名 -> 别名映射；Ant 全名（XxxOutlined）-> 去后缀取语义 -> 别名映射；直接同名。
 */
export function resolveIcon(name?: string | null): Component {
  if (!name || isImageIcon(name)) return directMap[FALLBACK_ICON]
  const key = name.trim()

  // 1) 语义短名（user / setting / file-search ...）
  const bySemantic = semanticComponent(key)
  if (bySemantic) return bySemantic

  // 2) 当前库里的直接同名（如切到 ant 时的 UserOutlined，或 remix 时的 RiUserLine）
  if (directMap[key]) return directMap[key]

  // 3) Ant 全名兼容：DatabaseOutlined -> database；CrossOutlined -> cross
  const withoutSuffix = key.replace(/(Outlined|Filled|TwoTone|Line|Fill)$/i, '')
  const byStripped = semanticComponent(withoutSuffix) || semanticComponent(withoutSuffix.toLowerCase())
  if (byStripped) return byStripped

  // 4) 大小写不敏感的直连（Remix 组件名 RiUserLine 等）
  const lowerKey = key.toLowerCase()
  const hit = Object.keys(directMap).find((n) => n.toLowerCase() === lowerKey)
  if (hit) return directMap[hit]

  return directMap[FALLBACK_ICON]
}

export function renderIcon(name?: string | null) {
  return () => {
    if (isImageIcon(name)) {
      return h('img', {
        src: resolveIconSrc(name),
        class: 'menu-custom-icon',
        alt: '',
      })
    }
    return h(resolveIcon(name))
  }
}
