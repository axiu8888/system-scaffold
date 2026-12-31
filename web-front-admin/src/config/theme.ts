import { brand, antdTheme } from './brand'

/** 用户可自定义的主题设置（偏好存 localStorage，与登录态隔离） */
export interface ThemeSettings {
  /** 主色：按钮、链接、选中文本等 */
  primary: string
  /** 副色：浅色背景、表头、选中背景等 */
  secondary: string
  /** 基础字号（px） */
  fontSize: number
  /** 字体是否加粗 */
  bold: boolean
}

const STORAGE_KEY = 'web_admin_theme_settings'

export const DEFAULT_THEME: ThemeSettings = {
  primary: brand.primary,
  secondary: brand.primarySoft,
  fontSize: 14,
  bold: false,
}

/** 预设主色 */
export const PRIMARY_PRESETS = [
  { label: '品牌青', value: '#0f766e' },
  { label: '科技蓝', value: '#2563eb' },
  { label: '靛蓝', value: '#4f46e5' },
  { label: '优雅紫', value: '#7c3aed' },
  { label: '活力橙', value: '#ea580c' },
  { label: '中国红', value: '#dc2626' },
  { label: '清新绿', value: '#16a34a' },
  { label: '石墨灰', value: '#334155' },
]

/** 预设副色（浅色辅助背景） */
export const SECONDARY_PRESETS = [
  { label: '浅青', value: '#ccfbf1' },
  { label: '浅蓝', value: '#eff6ff' },
  { label: '浅靛', value: '#eef2ff' },
  { label: '浅紫', value: '#f5f3ff' },
  { label: '浅橙', value: '#fff7ed' },
  { label: '浅红', value: '#fef2f2' },
  { label: '浅绿', value: '#f0fdf4' },
  { label: '浅灰', value: '#f1f5f9' },
]

function isHexColor(value: unknown): value is string {
  return typeof value === 'string' && /^#[0-9a-fA-F]{6}$/.test(value)
}

/** 读取已保存的主题设置，非法值回退默认 */
export function loadTheme(): ThemeSettings {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    if (!raw) return { ...DEFAULT_THEME }
    const parsed = JSON.parse(raw) as Partial<ThemeSettings>
    const fontSize = Number(parsed.fontSize)
    return {
      primary: isHexColor(parsed.primary) ? parsed.primary : DEFAULT_THEME.primary,
      secondary: isHexColor(parsed.secondary) ? parsed.secondary : DEFAULT_THEME.secondary,
      fontSize: Number.isFinite(fontSize) && fontSize >= 12 && fontSize <= 18
        ? Math.round(fontSize)
        : DEFAULT_THEME.fontSize,
      bold: Boolean(parsed.bold),
    }
  } catch {
    return { ...DEFAULT_THEME }
  }
}

export function saveTheme(settings: ThemeSettings) {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(settings))
  } catch {
    // 隐私模式下 localStorage 可能不可写，忽略即可
  }
}

/** 把主题应用到 CSS 变量与 body 类名，即时生效 */
export function applyTheme(settings: ThemeSettings) {
  const root = document.documentElement.style
  root.setProperty('--brand-primary', settings.primary)
  root.setProperty('--brand-primary-soft', settings.secondary)
  root.setProperty('--app-font-size', `${settings.fontSize}px`)
  root.setProperty('--app-font-weight', settings.bold ? '600' : '400')
  document.body.classList.toggle('theme-bold', settings.bold)
}

/**
 * 生成 Ant Design Vue ConfigProvider 的 theme 配置。
 * 注意：antd-vue 4 的 Table 不支持 headerBg/headerColor/rowHoverBg 组件 token，
 * 表头与行高亮由 global.css 中的 --brand-primary / --brand-primary-soft 变量控制。
 */
export function buildAntdTheme(settings: ThemeSettings) {
  return {
    ...antdTheme,
    token: {
      ...antdTheme.token,
      colorPrimary: settings.primary,
      colorInfo: settings.primary,
      fontSize: settings.fontSize,
    },
  }
}
