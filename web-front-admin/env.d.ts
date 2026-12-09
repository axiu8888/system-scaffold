/// <reference types="vite/client" />

declare module 'epubjs' {
  const ePub: any
  export default ePub
}

declare module '*.vue' {
  import type { DefineComponent } from 'vue'
  const component: DefineComponent<object, object, unknown>
  export default component
}
