import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import {
  applyTheme,
  buildAntdTheme,
  DEFAULT_THEME,
  loadTheme,
  saveTheme,
  type ThemeSettings,
} from '@/config/theme'

export const useThemeStore = defineStore('theme', () => {
  const settings = ref<ThemeSettings>(loadTheme())
  const antdConfig = computed(() => buildAntdTheme(settings.value))

  function update(patch: Partial<ThemeSettings>) {
    settings.value = { ...settings.value, ...patch }
    saveTheme(settings.value)
    applyTheme(settings.value)
  }

  function reset() {
    settings.value = { ...DEFAULT_THEME }
    saveTheme(settings.value)
    applyTheme(settings.value)
  }

  return { settings, antdConfig, update, reset }
})
