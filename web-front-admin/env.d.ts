/// <reference types="vite/client" />

/** 由 vite.config.ts 从 package.json 注入的前端版本号 */
declare const __APP_VERSION__: string

declare module 'epubjs' {
  const ePub: any
  export default ePub
}

declare module '*.vue' {
  import type { DefineComponent } from 'vue'
  const component: DefineComponent<object, object, unknown>
  export default component
}
