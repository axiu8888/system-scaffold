import { createApp } from 'vue'
import { createPinia } from 'pinia'
import Antd from 'ant-design-vue'
import 'ant-design-vue/dist/reset.css'
import ElementPlus from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import './styles/global.css'
import App from './App.vue'
import router from './router'
import { setupRouterGuard } from './router/guard'
import { setupPermissionDirective } from './directives/permission'
import { registerModalDefaults } from './utils/registerModal'
import { brand, applyBrandCssVars } from './config/brand'
import { applyTheme, loadTheme } from './config/theme'

// 注入品牌：浏览器标题、favicon、CSS 变量（--brand-*），再叠加用户自定义主题
document.title = brand.name
applyBrandCssVars()
applyTheme(loadTheme())
const favicon = document.querySelector<HTMLLinkElement>('link[rel="icon"]')
if (favicon && brand.shortName) favicon.href = makeFavicon(brand.shortName, brand.primary)

/** 用系统简称生成一个 data-URL favicon（圆角底色 + 文字），无需额外图片资源 */
function makeFavicon(text: string, bg: string): string {
  const svg = `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 64 64"><rect width="64" height="64" rx="14" fill="${bg}"/><text x="32" y="44" font-size="36" text-anchor="middle" fill="#fff" font-family="sans-serif">${text}</text></svg>`
  return `data:image/svg+xml,${encodeURIComponent(svg)}`
}

const app = createApp(App)
const pinia = createPinia()

app.config.errorHandler = (err, _instance, info) => {
  console.error('[Vue Error]', info, err)
}

app.use(pinia)
setupRouterGuard(router, pinia)
app.use(router)
app.use(Antd)
registerModalDefaults(app)
app.use(ElementPlus, { locale: zhCn })
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}
setupPermissionDirective(app)

app.mount('#app')
