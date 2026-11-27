/** 菜单打开方式 */
export type MenuOpenMode = 'internal' | 'external' | 'iframe'

export const IFRAME_COMPONENT = 'system/Iframe'

export function isHttpUrl(value?: string | null): boolean {
  return !!value && /^https?:\/\//i.test(value.trim())
}

export function detectOpenMode(input: {
  url?: string | null
  component?: string | null
  internalOrExternal?: boolean | null
}): MenuOpenMode {
  if (input.internalOrExternal) return 'external'
  if (input.component === IFRAME_COMPONENT || isHttpUrl(input.url)) return 'iframe'
  return 'internal'
}

export function iframeRoutePath(id?: string | null): string {
  return `/iframe/${id || 'unknown'}`
}
