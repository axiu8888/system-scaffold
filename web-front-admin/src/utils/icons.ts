import { h, type Component } from 'vue'
import * as AntIcons from '@ant-design/icons-vue'
import { AppstoreOutlined } from '@ant-design/icons-vue'

export type IconOption = { value: string; label: string; component: Component }

const SKIP = new Set([
  'default',
  'createFromIconfontCN',
  'getTwoToneColor',
  'setTwoToneColor',
  'IconProvider',
])

/** 历史短名兼容（种子数据 / Jeecg） */
const SHORT_ALIASES: Record<string, string> = {
  setting: 'SettingOutlined',
  dashboard: 'DashboardOutlined',
  appstore: 'AppstoreOutlined',
  user: 'UserOutlined',
  team: 'TeamOutlined',
  cluster: 'ClusterOutlined',
  apartment: 'ApartmentOutlined',
  bank: 'BankOutlined',
  home: 'HomeOutlined',
  menu: 'MenuOutlined',
  bars: 'BarsOutlined',
  book: 'BookOutlined',
  file: 'FileOutlined',
  folder: 'FolderOpenOutlined',
  form: 'FormOutlined',
  shop: 'ShopOutlined',
  medicine: 'MedicineBoxOutlined',
  delete: 'DeleteOutlined',
  schedule: 'ScheduleOutlined',
  clock: 'ClockCircleOutlined',
}

function isIconComponent(name: string, value: unknown): value is Component {
  if (SKIP.has(name)) return false
  if (typeof value !== 'object' && typeof value !== 'function') return false
  return /(Outlined|Filled|TwoTone)$/.test(name)
}

/** 全部 Ant Design Icons（Outlined 优先展示） */
export const allIcons: IconOption[] = Object.keys(AntIcons)
  .filter((name) => isIconComponent(name, (AntIcons as Record<string, unknown>)[name]))
  .sort((a, b) => a.localeCompare(b))
  .map((name) => ({
    value: name,
    label: name.replace(/(Outlined|Filled|TwoTone)$/, ''),
    component: (AntIcons as Record<string, Component>)[name],
  }))

/** 选择器默认展示 Outlined，数量足够且风格统一 */
export const presetIcons: IconOption[] = allIcons.filter((i) => i.value.endsWith('Outlined'))

const iconMap: Record<string, Component> = {}
for (const item of allIcons) {
  iconMap[item.value] = item.component
}
for (const [short, full] of Object.entries(SHORT_ALIASES)) {
  if (iconMap[full]) iconMap[short] = iconMap[full]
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
  // filedesk 文件：走公开图标预览接口（<img> 无法带 token，fileId 随机不可枚举）
  if (key.startsWith('filedesk:')) return `/api/preview/icon/${encodeURIComponent(key.slice('filedesk:'.length))}`
  if (key.startsWith('/api/files/')) return key
  if (key.startsWith('/files/')) return `/api${key}`
  return key
}

export function resolveIcon(name?: string | null): Component {
  if (!name || isImageIcon(name)) return AppstoreOutlined
  const key = name.trim()
  if (iconMap[key]) return iconMap[key]
  const aliased = SHORT_ALIASES[key.toLowerCase()]
  if (aliased && iconMap[aliased]) return iconMap[aliased]
  const outlined = key.endsWith('Outlined') ? key : `${key}Outlined`
  return iconMap[outlined] || iconMap[key.replace(/Outlined$/i, '').toLowerCase()] || AppstoreOutlined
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
