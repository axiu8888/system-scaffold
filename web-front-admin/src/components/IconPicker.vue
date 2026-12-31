<template>
  <div class="icon-picker">
    <div class="preview-row">
      <div class="preview-box">
        <img v-if="isImageIcon(modelValue)" :src="resolveIconSrc(modelValue)" alt="" class="preview-img" />
        <component :is="resolveIcon(modelValue)" v-else class="preview-ant" />
      </div>
      <div class="preview-actions">
        <a-button size="small" @click="open = true">选择图标</a-button>
        <a-button v-if="modelValue" size="small" type="link" danger @click="emit('update:modelValue', '')">
          清除
        </a-button>
      </div>
    </div>
    <div v-if="modelValue" class="current-value">当前：{{ modelValue }}</div>

    <a-modal
      v-model:open="open"
      title="选择图标"
      :footer="null"
      width="920px"
      destroy-on-close
    >
      <div class="picker-toolbar">
        <a-radio-group v-model:value="sourceTab" size="small" button-style="solid">
          <a-radio-button value="builtin">内置图标</a-radio-button>
          <a-radio-button value="uploaded">我的上传</a-radio-button>
        </a-radio-group>
        <template v-if="sourceTab === 'builtin'">
          <a-input
            v-model:value="keyword"
            allow-clear
            placeholder="搜索图标，如 user / setting / medicine"
            style="max-width: 260px"
          />
          <a-radio-group v-model:value="styleFilter" size="small" button-style="solid">
            <a-radio-button value="Outlined">线框</a-radio-button>
            <a-radio-button value="Filled">实心</a-radio-button>
            <a-radio-button value="TwoTone">双色</a-radio-button>
            <a-radio-button value="all">全部</a-radio-button>
          </a-radio-group>
          <span class="count">共 {{ filteredIcons.length }} 个</span>
        </template>
        <template v-else>
          <span class="count">共 {{ uploadedFiles.length }} 张</span>
          <a-upload
            :show-upload-list="false"
            accept="image/png,image/jpeg,image/jpg,image/gif,image/webp,image/svg+xml,.ico"
            :custom-request="handleUpload"
          >
            <a-button size="small" type="dashed" :loading="uploading">自定义上传</a-button>
          </a-upload>
        </template>
      </div>

      <!-- 内置图标网格 -->
      <div v-if="sourceTab === 'builtin'" class="icon-grid">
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

      <!-- 我的上传网格 -->
      <div v-else class="icon-grid">
        <div
          v-for="f in uploadedFiles"
          :key="f.fileId"
          class="icon-cell upload-cell"
          :class="{ active: modelValue === 'filedesk:' + f.fileId }"
        >
          <img :src="iconSrc(f.fileId)" class="icon-img" :title="'预览：' + f.fileName" @click="openPreview(f)" />
          <a-button type="text" size="small" class="cell-del" title="删除" @click.stop="removeIcon(f)">
            <DeleteOutlined />
          </a-button>
          <span class="icon-label" :title="f.fileName">{{ f.fileName }}</span>
          <a-button size="small" type="link" class="cell-use" @click="pick('filedesk:' + f.fileId)">
            {{ modelValue === 'filedesk:' + f.fileId ? '已选用' : '选用' }}
          </a-button>
        </div>
        <div v-if="!uploadedFiles.length" class="empty">
          {{ uploadedLoading ? '加载中…' : '还没有上传过图片，点上方「自定义上传」添加' }}
        </div>
      </div>
    </a-modal>

    <!-- 图片大图预览 -->
    <a-modal v-model:open="previewVisible" :title="previewName" :footer="null" width="640px">
      <div class="preview-large-wrap">
        <img v-if="previewFileId" :src="iconSrc(previewFileId)" class="preview-large" />
      </div>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { message } from 'ant-design-vue'
import type { UploadRequestOption } from 'ant-design-vue/es/vc-upload/interface'
import http from '@/filedesk/api/http'
import { DeleteOutlined } from '@ant-design/icons-vue'

interface IconFile { fileId: string; fileName: string }
import {
  allIcons,
  isImageIcon,
  resolveIcon,
  resolveIconSrc,
} from '@/utils/icons'

const props = defineProps<{
  modelValue?: string
}>()

const emit = defineEmits<{
  'update:modelValue': [value: string]
}>()

const open = ref(false)
const uploading = ref(false)
const keyword = ref('')
const styleFilter = ref<'Outlined' | 'Filled' | 'TwoTone' | 'all'>('Outlined')
const sourceTab = ref<'builtin' | 'uploaded'>('builtin')
const uploadedFiles = ref<IconFile[]>([])
const uploadedLoading = ref(false)
// 大图预览
const previewVisible = ref(false)
const previewFileId = ref('')
const previewName = ref('图片预览')
function openPreview(f: IconFile) {
  previewFileId.value = f.fileId
  previewName.value = f.fileName
  previewVisible.value = true
}
// 删除图标
async function removeIcon(f: IconFile) {
  try {
    await http.delete(`/disk/icon/${encodeURIComponent(f.fileId)}`)
    if (props.modelValue === `filedesk:${f.fileId}`) emit('update:modelValue', '')
    message.success('已删除')
    loadUploaded()
  } catch (e: unknown) {
    message.error('删除失败：' + ((e as Error)?.message || '请重试'))
  }
}

/** 图标预览地址（公开接口，<img> 直接可显示） */
function iconSrc(fileId: string) { return `/api/preview/icon/${encodeURIComponent(fileId)}` }

async function loadUploaded() {
  uploadedLoading.value = true
  try {
    const { data } = await http.get<{ result: IconFile[] }>('/disk/icon/list')
    uploadedFiles.value = data.result ?? []
  } catch (e: unknown) {
    uploadedFiles.value = []
    message.error('加载已上传图片失败：' + ((e as Error)?.message || '请确认后端已重启'))
  } finally {
    uploadedLoading.value = false
  }
}

// 打开弹窗时加载已上传图片；切到「我的上传」也刷新一次
watch(open, (v) => { if (v) loadUploaded() })
watch(sourceTab, (v) => { if (v === 'uploaded') loadUploaded() })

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
    const form = new FormData()
    form.append('file', file)
    const { data } = await http.post<{ result: { fileId: string }; message?: string }>('/disk/icon/upload', form)
    const fileId = data.result?.fileId
    if (!fileId) throw new Error(data.message || '上传失败')
    emit('update:modelValue', `filedesk:${fileId}`)
    message.success('上传成功')
    loadUploaded()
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
  grid-auto-rows: min-content;
  align-content: start;
  gap: 8px;
  min-height: 480px;
  max-height: 480px;
  overflow: auto;
  padding-right: 4px;
}

/* 我的上传格子：图片预览/删除/选用 */
.upload-cell { position: relative; gap: 6px; }
.upload-cell .icon-img { cursor: zoom-in; }
.cell-del {
  position: absolute; top: 2px; right: 2px;
  width: 20px !important; height: 20px !important;
  padding: 0 !important; color: #ff4d4f;
}
.cell-use { padding: 0 !important; height: 20px !important; }

.preview-large-wrap { display: flex; align-items: center; justify-content: center; min-height: 240px; background: #fafbfc; border-radius: 8px; }
.preview-large { max-width: 100%; max-height: 480px; object-fit: contain; }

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
  border-color: var(--app-primary, #2563eb);
  color: var(--app-primary, #2563eb);
}

.icon-cell.active {
  border-color: var(--app-primary, #2563eb);
  background: var(--app-primary-soft, #eff6ff);
  color: var(--app-primary, #2563eb);
}

.icon-glyph {
  font-size: 18px;
}

.icon-img {
  width: 28px;
  height: 28px;
  object-fit: contain;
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
