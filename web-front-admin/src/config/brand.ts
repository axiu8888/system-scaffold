/**
 * 品牌统一配置（后台 web-admin）。
 *
 * 改这里即可全站替换系统名 / 简称 / 主题色 / 圆角 / 字体：
 *  - 系统名、简称：侧边栏 Logo、首页等统一引用
 *  - 主题色：注入到 Ant Design Vue 的 ConfigProvider token（见 App.vue）
 *  - 颜色/圆角：注入为 CSS 变量 --brand-*（见 main.ts），样式里用 var(--brand-primary) 等
 *  - document.title 与 favicon：由 main.ts 启动时设置
 *
 * 前台 web-front 有一份同结构配置（src/config/brand.ts）。
 * 想让前后台品牌完全一致，把两份文件的字段值改成相同即可。
 */
export const brand = {
  /** 系统全称：浏览器标签、侧边栏 Logo */
  name: '系统管理',
  /** 简称：侧边栏收起时的 Logo 文字 */
  shortName: '系统',
  /** 主色（按钮、链接、选中态、主题色） */
  primary: '#2563eb',
  /** 主色浅色（选中背景、hover） */
  primarySoft: '#eff6ff',
  /** 成功 / 警告 / 错误色 */
  success: '#16a34a',
  warning: '#d97706',
  error: '#dc2626',
  /** 正文 / 次要文字色 */
  textBase: '#1e293b',
  textMuted: '#64748b',
  /** 边框 / 页面底色 / 面板底色 */
  border: '#e6ebf2',
  bg: '#f3f5f9',
  panel: '#ffffff',
  /** 侧边栏底色（后台深色侧栏） */
  sider: '#111827',
  /** 圆角（普通 / 大） */
  radius: 8,
  radiusLG: 12,
  /** 字体族 */
  fontFamily: "'IBM Plex Sans', 'PingFang SC', 'Microsoft YaHei', sans-serif",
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
  root.setProperty('--brand-sider', brand.sider)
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
    fontSize: 14,
    controlHeight: 34,
    fontFamily: brand.fontFamily,
  },
  components: {
    Table: {
      headerBg: '#f8fafc',
      headerColor: '#475569',
      headerSplitColor: 'transparent',
      rowHoverBg: '#f1f5ff',
      borderColor: '#eef1f6',
      cellPaddingBlock: 12,
    },
    Modal: {
      titleFontSize: 16,
      titleColor: '#0f172a',
      headerBg: '#ffffff',
    },
    Form: {
      labelColor: '#475569',
      verticalLabelPadding: '0 0 6px',
    },
    Button: {
      fontWeight: 500,
      primaryShadow: `0 2px 6px rgba(37, 99, 235, 0.24)`,
    },
    Input: {
      activeShadow: '0 0 0 3px rgba(37, 99, 235, 0.1)',
    },
  },
}
