/**
 * 品牌统一配置（前台 web）。
 *
 * 改这里即可全站替换系统名 / 简称 / Logo / 主题色 / 圆角 / 字体：
 *  - 系统名、简称：侧边栏 Logo、首页、登录页等统一引用
 *  - 主题色：注入到 Ant Design Vue 的 ConfigProvider token（见 App.vue）
 *  - 颜色/圆角：注入为 CSS 变量 --brand-*（见 main.ts），样式里用 var(--brand-primary) 等
 *  - document.title 与 favicon：由 main.ts 启动时设置
 *
 * 后台 web-admin 有一份同结构配置（src/config/brand.ts），两份都改可保持前后台品牌一致。
 */
export const brand = {
  /** 系统全称：浏览器标签、侧边栏 Logo、首页、登录页 */
  name: '前后端管理系统',
  /** 简称：Logo 图标文字、紧凑场景 */
  shortName: '前',
  /** 首页副标题 / 标语 */
  tagline: '通用前端骨架 · 登录 / 路由 / 请求',
  /** 主色（按钮、链接、选中态、主题色） */
  primary: '#0f766e',
  /** 主色浅色（选中背景、hover、标签底） */
  primarySoft: '#ccfbf1',
  /** 成功 / 警告 / 错误色 */
  success: '#16a34a',
  warning: '#d97706',
  error: '#dc2626',
  /** 正文 / 次要文字色 */
  textBase: '#152033',
  textMuted: '#5b6b7c',
  /** 边框 / 页面底色 / 面板底色 */
  border: '#dbe4ee',
  bg: '#f4f7fb',
  panel: '#ffffff',
  /** 圆角（普通 / 大） */
  radius: 8,
  radiusLG: 12,
  /** 字体族 */
  fontFamily: "'IBM Plex Sans', 'Segoe UI', sans-serif",
  /** 图标库：'ant' = Ant Design Icons；'remix' = Remix Icon（全站图标风格统一切换） */
  iconProvider: 'ant' as 'ant' | 'remix',
} as const

/** 把品牌颜色/圆角注入为 CSS 变量，样式里用 var(--brand-*) 引用 */
export function applyBrandCssVars() {
  const root = document.documentElement.style
  root.setProperty('--brand-primary', brand.primary)
  root.setProperty('--brand-primary-soft', brand.primarySoft)
  root.setProperty('--brand-success', brand.success)
  root.setProperty('--brand-warning', brand.warning)
  root.setProperty('--brand-error', brand.error)
  root.setProperty('--brand-text', brand.textBase)
  root.setProperty('--brand-text-muted', brand.textMuted)
  root.setProperty('--brand-border', brand.border)
  root.setProperty('--brand-bg', brand.bg)
  root.setProperty('--brand-panel', brand.panel)
  root.setProperty('--brand-radius', `${brand.radius}px`)
  root.setProperty('--brand-radius-lg', `${brand.radiusLG}px`)
}

/** Ant Design Vue ConfigProvider 的 theme.token / components 配置 */
export const antdTheme = {
  token: {
    colorPrimary: brand.primary,
    colorInfo: brand.primary,
    colorSuccess: brand.success,
    colorWarning: brand.warning,
    colorError: brand.error,
    colorTextBase: brand.textBase,
    colorBorder: brand.border,
    colorBgLayout: brand.bg,
    borderRadius: brand.radius,
    borderRadiusLG: brand.radiusLG,
    fontFamily: brand.fontFamily,
  },
  components: {
    Table: {
      headerBg: brand.primarySoft,
      headerColor: brand.primary,
      rowHoverBg: brand.primarySoft,
    },
  },
}
