<template>
  <a-modal
    :open="open"
    title="主题设置"
    :footer="null"
    :width="480"
    destroy-on-close
    @update:open="(val: boolean) => emit('update:open', val)"
  >
    <div class="theme-section">
      <div class="theme-section-head">
        <span class="theme-label">主色</span>
        <label class="color-custom">
          <span>自定义</span>
          <input
            type="color"
            :value="themeStore.settings.primary"
            @input="onColorInput('primary', $event)"
          />
        </label>
      </div>
      <div class="color-swatches">
        <button
          v-for="item in PRIMARY_PRESETS"
          :key="item.value"
          type="button"
          class="color-swatch"
          :class="{ active: themeStore.settings.primary.toLowerCase() === item.value.toLowerCase() }"
          :style="{ backgroundColor: item.value }"
          :title="item.label"
          @click="themeStore.update({ primary: item.value })"
        />
      </div>
    </div>

    <div class="theme-section">
      <div class="theme-section-head">
        <span class="theme-label">副色</span>
        <label class="color-custom">
          <span>自定义</span>
          <input
            type="color"
            :value="themeStore.settings.secondary"
            @input="onColorInput('secondary', $event)"
          />
        </label>
      </div>
      <div class="color-swatches">
        <button
          v-for="item in SECONDARY_PRESETS"
          :key="item.value"
          type="button"
          class="color-swatch"
          :class="{ active: themeStore.settings.secondary.toLowerCase() === item.value.toLowerCase() }"
          :style="{ backgroundColor: item.value }"
          :title="item.label"
          @click="themeStore.update({ secondary: item.value })"
        />
      </div>
    </div>

    <div class="theme-section">
      <div class="theme-section-head">
        <span class="theme-label">字体大小</span>
        <span class="theme-value">{{ themeStore.settings.fontSize }}px</span>
      </div>
      <a-slider
        :min="12"
        :max="18"
        :step="1"
        :value="themeStore.settings.fontSize"
        :marks="{ 12: '小', 14: '标准', 16: '大', 18: '特大' }"
        @change="onFontSizeChange"
      />
    </div>

    <div class="theme-section theme-row">
      <div>
        <div class="theme-label">字体加粗</div>
        <div class="theme-hint">开启后正文与主要控件使用加粗字重</div>
      </div>
      <a-switch :checked="themeStore.settings.bold" @change="onBoldChange" />
    </div>

    <div class="theme-footer">
      <span class="theme-hint">设置即时生效并自动保存</span>
      <a-button size="small" @click="themeStore.reset()">恢复默认</a-button>
    </div>
  </a-modal>
</template>

<script setup lang="ts">
import { useThemeStore } from '@/stores/theme'
import { PRIMARY_PRESETS, SECONDARY_PRESETS } from '@/config/theme'

defineProps<{ open: boolean }>()
const emit = defineEmits<{ 'update:open': [value: boolean] }>()
const themeStore = useThemeStore()

function onColorInput(key: 'primary' | 'secondary', event: Event) {
  const value = (event.target as HTMLInputElement).value
  if (/^#[0-9a-fA-F]{6}$/.test(value)) {
    themeStore.update({ [key]: value })
  }
}

function onFontSizeChange(value: unknown) {
  if (typeof value === 'number') {
    themeStore.update({ fontSize: value })
  }
}

function onBoldChange(value: unknown) {
  themeStore.update({ bold: Boolean(value) })
}
</script>

<style scoped>
.theme-section {
  padding: 12px 0;
  border-bottom: 1px solid var(--app-line, #dbe4ee);
}

.theme-section:first-child {
  padding-top: 0;
}

.theme-section-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;
}

.theme-label {
  font-size: 14px;
  font-weight: 600;
}

.theme-value {
  font-size: 13px;
  color: var(--app-muted, #5b6b7c);
}

.theme-hint {
  font-size: 12px;
  color: var(--app-muted, #5b6b7c);
}

.color-swatches {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.color-swatch {
  width: 28px;
  height: 28px;
  border-radius: 6px;
  border: 2px solid transparent;
  cursor: pointer;
  padding: 0;
  outline: none;
  box-shadow: inset 0 0 0 1px rgba(0, 0, 0, 0.08);
}

.color-swatch:hover {
  transform: scale(1.08);
}

.color-swatch.active {
  border-color: var(--app-ink, #152033);
  box-shadow: 0 0 0 2px #fff inset;
}

.theme-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.color-custom {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: var(--app-muted, #5b6b7c);
  cursor: pointer;
}

.color-custom input {
  width: 26px;
  height: 26px;
  padding: 0;
  border: 1px solid var(--app-line, #dbe4ee);
  border-radius: 4px;
  background: transparent;
  cursor: pointer;
}

.theme-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 14px;
}
</style>
