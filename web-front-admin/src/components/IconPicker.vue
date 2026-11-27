<template>
  <div class="icon-picker">
    <div class="preview-row">
      <div class="preview-box">
        <img v-if="isImageIcon(modelValue)" :src="resolveIconSrc(modelValue)" alt="" class="preview-img" />
        <component :is="resolveIcon(modelValue)" v-else class="preview-ant" />
      </div>
      <div class="preview-actions">
        <a-button size="small" @click="open = true">选择图标</a-button>
        <a-upload
          :show-upload-list="false"
          accept="image/png,image/jpeg,image/jpg,image/gif,image/webp,image/svg+xml,.ico"
          :custom-request="handleUpload"
        >
          <a-button size="small" :loading="uploading">自定义上传</a-button>
        </a-upload>
        <a-button v-if="modelValue" size="small" type="link" danger @click="emit('update:modelValue', '')">
          清除
        </a-button>
      </div>
    </div>
    <div v-if="modelValue" class="current-value">当前：{{ modelValue }}</div>

    <a-modal
      v-model:open="open"
      title="选择菜单图标（Ant Design Icons）"
      :footer="null"
      width="920px"
      destroy-on-close
    >
      <div class="picker-toolbar">
        <a-input
          v-model:value="keyword"
          allow-clear
          placeholder="搜索图标，如 user / setting / medicine"
          style="max-width: 320px"
        />
        <a-radio-group v-model:value="styleFilter" size="small" button-style="solid">
          <a-radio-button value="Outlined">线框</a-radio-button>
          <a-radio-button value="Filled">实心</a-radio-button>
          <a-radio-button value="TwoTone">双色</a-radio-button>
          <a-radio-button value="all">全部</a-radio-button>
        </a-radio-group>
        <span class="count">共 {{ filteredIcons.length }} 个</span>
      </div>

      <div class="icon-grid">
        <button
          v-for="item in filteredIcons"
          :key="item.value"
          type="button"
          class="icon-cell"
          :class="{ active: modelValue === item.value || modelValue === item.label.toLowerCase() }"
          :title="item.value"
          @click="pick(item.value)"
        >
          <component :is="item.component" class="icon-glyph" />
          <span class="icon-label">{{ item.label }}</span>
        </button>
        <div v-if="!filteredIcons.length" class="empty">没有匹配的图标</div>
      </div>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { message } from 'ant-design-vue'
import type { UploadRequestOption } from 'ant-design-vue/es/vc-upload/interface'
import { uploadFile } from '@/api/file'
import {
  allIcons,
  isImageIcon,
  resolveIcon,
  resolveIconSrc,
} from '@/utils/icons'

defineProps<{
  modelValue?: string
}>()

const emit = defineEmits<{
  'update:modelValue': [value: string]
}>()

const open = ref(false)
const uploading = ref(false)
const keyword = ref('')
const styleFilter = ref<'Outlined' | 'Filled' | 'TwoTone' | 'all'>('Outlined')

const filteredIcons = computed(() => {
  const kw = keyword.value.trim().toLowerCase()
  return allIcons.filter((item) => {
    if (styleFilter.value !== 'all' && !item.value.endsWith(styleFilter.value)) {
      return false
    }
    if (!kw) return true
    return item.value.toLowerCase().includes(kw) || item.label.toLowerCase().includes(kw)
  })
})

function pick(value: string) {
  emit('update:modelValue', value)
  open.value = false
}

async function handleUpload(option: UploadRequestOption) {
  const file = option.file as File
  if (!file) return
  uploading.value = true
  try {
    const { data } = await uploadFile(file)
    const result = (data.result ?? data.data) as { url?: string } | undefined
    const url = result?.url
    if (!url) throw new Error(data.message || data.msg || '上传失败')
    emit('update:modelValue', url)
    message.success('上传成功')
    option.onSuccess?.(data)
  } catch (e: unknown) {
    const err = e as Error
    message.error(err.message || '上传失败')
    option.onError?.(err as Error & { status?: number })
  } finally {
    uploading.value = false
  }
}
</script>

<style scoped>
.icon-picker {
  width: 100%;
}

.preview-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.preview-box {
  width: 40px;
  height: 40px;
  border: 1px solid var(--app-line, #e6ebef);
  border-radius: 8px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: #fafbfc;
  flex-shrink: 0;
}

.preview-img {
  width: 22px;
  height: 22px;
  object-fit: contain;
}

.preview-ant {
  font-size: 18px;
  color: var(--app-primary, #1677ff);
}

.preview-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
}

.current-value {
  margin-top: 8px;
  font-size: 12px;
  color: var(--app-muted, #6b7780);
  word-break: break-all;
}

.picker-toolbar {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.count {
  color: var(--app-muted, #6b7780);
  font-size: 12px;
}

.icon-grid {
  display: grid;
  grid-template-columns: repeat(8, minmax(0, 1fr));
  gap: 8px;
  max-height: 480px;
  overflow: auto;
  padding-right: 4px;
}

.icon-cell {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  padding: 10px 4px;
  border: 1px solid var(--app-line, #e6ebef);
  border-radius: 8px;
  background: #fff;
  cursor: pointer;
  transition: all 0.15s ease;
  min-width: 0;
}

.icon-cell:hover {
  border-color: #91caff;
  color: #1677ff;
}

.icon-cell.active {
  border-color: #1677ff;
  background: #e6f4ff;
  color: #1677ff;
}

.icon-glyph {
  font-size: 18px;
}

.icon-label {
  font-size: 11px;
  color: inherit;
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.empty {
  grid-column: 1 / -1;
  text-align: center;
  color: var(--app-muted, #6b7780);
  padding: 24px 0;
}

@media (max-width: 900px) {
  .icon-grid {
    grid-template-columns: repeat(5, minmax(0, 1fr));
  }
}
</style>
