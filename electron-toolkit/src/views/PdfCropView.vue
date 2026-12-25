<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount, computed } from 'vue'
import type { ToolManifest, CropRegion } from '../../tools/core/types'
import type { InvokeResult } from '../api'
import { invokeApi } from '../ipc'
import AppIcon from '../components/AppIcon.vue'
import { toolIcon } from '../tool-icons'

const props = defineProps<{ manifest: ToolManifest }>()

const file = ref('')
const pages = ref('1')
const scale = ref(2)
const format = ref('png')
const quality = ref(0.92)
const outDir = ref('')

const pageNo = ref(1)
const previewScale = ref(1)
const preview = ref<{ dataUrl: string; width: number; height: number } | null>(null)
const previewError = ref('')
const loadingPreview = ref(false)

const regions = ref<Array<CropRegion & { id: number }>>([])
const stage = ref<HTMLElement | null>(null)
const dragging = ref(false)
const dragStart = ref({ x: 0, y: 0 })
const dragCur = ref({ x: 0, y: 0 })
let seq = 1

const executing = ref(false)
const progress = ref(0)
const progressMsg = ref('')
const result = ref<InvokeResult | null>(null)
const error = ref('')

let offProgress: (() => void) | null = null

onMounted(() => {
  offProgress = window.api.onProgress((p) => {
    progress.value = p.percent
    progressMsg.value = p.message || ''
  })
})
onBeforeUnmount(() => { offProgress?.() })

const regionJson = computed(() => JSON.stringify(
  regions.value.map(({ name, x, y, w, h }) => ({ name, x, y, w, h })),
))

async function chooseFile() {
  const path = await window.api.openFile({ title: '选择 PDF 文件', filters: [{ name: 'PDF 文件', extensions: ['pdf'] }] })
  if (!path) return
  file.value = path
  pageNo.value = 1
  regions.value = []
  await loadPreview()
}

async function loadPreview() {
  if (!file.value) return
  loadingPreview.value = true
  previewError.value = ''
  try {
    preview.value = await window.api.preview(file.value, pageNo.value, previewScale.value)
  } catch (e: any) {
    previewError.value = e?.message || String(e)
    preview.value = null
  } finally {
    loadingPreview.value = false
  }
}

function onMouseDown(e: MouseEvent) {
  if (!stage.value) return
  const rect = stage.value.getBoundingClientRect()
  const x = Math.min(1, Math.max(0, (e.clientX - rect.left) / rect.width))
  const y = Math.min(1, Math.max(0, (e.clientY - rect.top) / rect.height))
  dragging.value = true
  dragStart.value = { x, y }
  dragCur.value = { x, y }
}

function onMouseMove(e: MouseEvent) {
  if (!dragging.value || !stage.value) return
  const rect = stage.value.getBoundingClientRect()
  dragCur.value = {
    x: Math.min(1, Math.max(0, (e.clientX - rect.left) / rect.width)),
    y: Math.min(1, Math.max(0, (e.clientY - rect.top) / rect.height)),
  }
}

function onMouseUp() {
  if (!dragging.value) return
  dragging.value = false
  const x = Math.min(dragStart.value.x, dragCur.value.x)
  const y = Math.min(dragStart.value.y, dragCur.value.y)
  const w = Math.abs(dragCur.value.x - dragStart.value.x)
  const h = Math.abs(dragCur.value.y - dragStart.value.y)
  if (w > 0.01 && h > 0.01) {
    regions.value.push({ id: seq++, name: `区域${regions.value.length + 1}`, x, y, w, h })
  }
}

function removeRegion(id: number) {
  regions.value = regions.value.filter((r) => r.id !== id).map((r, i) => ({ ...r, name: `区域${i + 1}` }))
}

function clearRegions() { regions.value = [] }

const dragBox = computed(() => {
  const x = Math.min(dragStart.value.x, dragCur.value.x)
  const y = Math.min(dragStart.value.y, dragCur.value.y)
  return {
    left: `${x * 100}%`, top: `${y * 100}%`,
    width: `${Math.abs(dragCur.value.x - dragStart.value.x) * 100}%`,
    height: `${Math.abs(dragCur.value.y - dragStart.value.y) * 100}%`,
  }
})

async function execute() {
  error.value = ''
  result.value = null
  if (!file.value) { error.value = '请先选择 PDF 文件'; return }
  if (regions.value.length === 0) { error.value = '请在预览图上拖拽框选至少一个区域'; return }
  executing.value = true
  progress.value = 0
  try {
    result.value = await invokeApi('pdfCrop', {
      file: file.value,
      pages: pages.value,
      regions: regionJson.value,
      scale: scale.value,
      format: format.value,
      quality: quality.value,
      outDir: outDir.value,
    })
  } catch (e: any) {
    error.value = e?.message || String(e)
  } finally {
    executing.value = false
  }
}

async function chooseOutDir() {
  const dir = await window.api.openDir()
  if (dir) outDir.value = dir
}

function reveal(target: string) {
  window.api.reveal(target)
}
</script>

<template>
  <div class="crop-view">
    <div class="page-head">
      <span class="head-icon"><AppIcon :name="toolIcon('pdfCrop')" :size="18" /></span>
      <div>
        <h1>{{ manifest.name }}</h1>
        <p>{{ manifest.description }}</p>
      </div>
    </div>

    <div class="layout">
      <div class="preview-panel card">
        <div class="panel-title">预览 · 拖拽框选区域</div>
        <div class="preview-toolbar">
          <button class="btn btn-sm" @click="chooseFile"><AppIcon name="file" :size="14" /> 选择 PDF</button>
          <span class="page-ctrl">第 <input class="mini-input" type="number" v-model.number="pageNo" min="1" @change="loadPreview" /> 页</span>
          <label class="page-ctrl">缩放
            <select v-model.number="previewScale" @change="loadPreview">
              <option :value="0.8">0.8x</option>
              <option :value="1">1x</option>
              <option :value="1.5">1.5x</option>
              <option :value="2">2x</option>
            </select>
          </label>
        </div>
        <div v-if="loadingPreview" class="state">正在渲染预览…</div>
        <div v-else-if="previewError" class="msg-err">{{ previewError }}</div>
        <div v-else-if="!preview" class="state">请先选择一个 PDF 文件</div>
        <div
          v-else
          ref="stage"
          class="stage"
          @mousedown="onMouseDown"
          @mousemove="onMouseMove"
          @mouseup="onMouseUp"
          @mouseleave="onMouseUp"
        >
          <img :src="preview.dataUrl" alt="PDF 预览" draggable="false" />
          <div
            v-for="r in regions"
            :key="r.id"
            class="region-box"
            :style="{ left: `${r.x * 100}%`, top: `${r.y * 100}%`, width: `${r.w * 100}%`, height: `${r.h * 100}%` }"
          >
            <span>{{ r.name }}</span>
          </div>
          <div v-if="dragging" class="drag-box" :style="dragBox"></div>
        </div>
        <div class="preview-foot">
          <span>已框选 {{ regions.length }} 个区域</span>
          <button class="btn btn-ghost btn-sm" :disabled="!regions.length" @click="clearRegions">清空</button>
        </div>
      </div>

      <div class="config-panel card">
        <div class="panel-title">导出参数</div>
        <div class="panel-body">
          <div class="field">
            <label class="field-label">PDF 文件</label>
            <div class="file-line">{{ file || '未选择' }}</div>
          </div>
          <div class="field">
            <label class="field-label">切图页码</label>
            <input class="field-input" v-model="pages" placeholder="如 1、1-3、all" />
            <div class="field-desc">对哪些页应用这些区域；框选基于当前预览页。</div>
          </div>
          <div class="two-col">
            <div class="field">
              <label class="field-label">清晰度</label>
              <select class="field-select" v-model.number="scale">
                <option :value="1">1x</option><option :value="2">2x</option>
                <option :value="3">3x</option><option :value="4">4x</option>
              </select>
            </div>
            <div class="field">
              <label class="field-label">格式</label>
              <select class="field-select" v-model="format">
                <option value="png">PNG</option><option value="jpeg">JPG</option>
              </select>
            </div>
          </div>
          <div class="field" v-if="format === 'jpeg'">
            <label class="field-label">JPG 质量：{{ quality }}</label>
            <input type="range" v-model.number="quality" min="0.1" max="1" step="0.05" />
          </div>
          <div class="field">
            <label class="field-label">输出目录</label>
            <div class="field-file">
              <input class="field-input" v-model="outDir" placeholder="留空则输出到 PDF 同目录" />
              <button class="btn btn-sm" @click="chooseOutDir">浏览</button>
            </div>
          </div>

          <div v-if="regions.length" class="region-list">
            <div v-for="r in regions" :key="r.id" class="region-item">
              <span class="region-tag">{{ r.name }}</span>
              <span class="region-coord">{{ (r.x*100).toFixed(1) }}, {{ (r.y*100).toFixed(1) }} · {{ (r.w*100).toFixed(1) }}×{{ (r.h*100).toFixed(1) }}</span>
              <button class="btn btn-ghost btn-sm" title="删除" @click="removeRegion(r.id)"><AppIcon name="trash" :size="13" /></button>
            </div>
          </div>

          <div class="action-bar">
            <button class="btn btn-primary" :disabled="executing" @click="execute">
              <AppIcon :name="executing ? 'stop' : 'play'" :size="14" />
              {{ executing ? '处理中…' : `开始切图（${regions.length} 个区域）` }}
            </button>
          </div>

          <div v-if="executing" class="progress-wrap">
            <div class="progress-track"><div class="progress-fill" :style="{ width: progress + '%' }"></div></div>
            <div class="progress-text">{{ progress }}% {{ progressMsg }}</div>
          </div>
          <div v-if="result" class="msg-ok">{{ result.message }}</div>
          <div v-if="error" class="msg-err">{{ error }}</div>
          <div v-if="result?.outputs" class="outputs">
            <div v-for="o in result.outputs" :key="o" class="output-line" @click="reveal(o)">
              <AppIcon name="file" :size="13" /> {{ o }}
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.crop-view { max-width: 1240px; padding: 24px 26px 40px; }
.page-head { display: flex; align-items: flex-start; gap: 12px; margin-bottom: 20px; }
.head-icon {
  width: 38px; height: 38px; flex: none; border-radius: 9px;
  display: inline-flex; align-items: center; justify-content: center;
  background: var(--gradient); color: #fff;
  box-shadow: 0 3px 10px rgba(79, 70, 229, .28);
}
.page-head h1 { margin: 0 0 4px; font-size: 18px; font-weight: 600; }
.page-head p { margin: 0; font-size: 12px; color: var(--text-muted); }
.layout { display: grid; grid-template-columns: 1.2fr 0.8fr; gap: 16px; align-items: start; }
.panel-title {
  display: flex; align-items: center; gap: 8px;
  font-size: 12px; font-weight: 600; color: var(--text-secondary);
  padding: 10px 14px; border-bottom: 1px solid var(--border); background: var(--surface-alt);
}
.panel-title::before { content: ''; width: 3px; height: 13px; border-radius: 2px; background: var(--brand); }
.preview-toolbar { display: flex; align-items: center; gap: 10px; padding: 10px 14px; font-size: 12px; color: var(--text-secondary); flex-wrap: wrap; border-bottom: 1px solid var(--border); }
.page-ctrl { display: inline-flex; align-items: center; gap: 5px; }
.mini-input { width: 52px; height: 28px; border: 1px solid var(--border-strong); border-radius: var(--radius); padding: 0 6px; }
.preview-toolbar select { height: 28px; border: 1px solid var(--border-strong); border-radius: var(--radius); padding: 0 6px; background: var(--surface); }
.state { padding: 48px 16px; }
.stage { position: relative; margin: 14px; border: 1px solid var(--border-strong); border-radius: 4px; overflow: hidden; cursor: crosshair; user-select: none; background: #eef0f3; }
.stage img { width: 100%; display: block; pointer-events: none; }
.region-box { position: absolute; border: 1px solid var(--accent); background: rgba(37, 99, 235, .1); pointer-events: none; }
.region-box span { position: absolute; top: -19px; left: -1px; background: var(--accent); color: #fff; font-size: 11px; padding: 1px 6px; border-radius: 3px 3px 0 0; }
.drag-box { position: absolute; border: 1px dashed var(--accent); background: rgba(37, 99, 235, .1); pointer-events: none; }
.preview-foot { display: flex; align-items: center; justify-content: space-between; padding: 0 14px 12px; font-size: 12px; color: var(--text-muted); }
.panel-body { padding: 14px; }
.field { margin-bottom: 14px; }
.field-label { display: block; font-size: 12px; font-weight: 600; margin-bottom: 5px; }
.field-desc { font-size: 11px; color: var(--text-muted); margin-top: 4px; }
.file-line { font-size: 12px; color: var(--text-secondary); background: var(--surface-alt); border: 1px solid var(--border); padding: 7px 9px; border-radius: var(--radius); word-break: break-all; }
.two-col { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; }
.region-list { margin-bottom: 14px; max-height: 160px; overflow: auto; border: 1px solid var(--border); border-radius: var(--radius); }
.region-item { display: flex; align-items: center; gap: 8px; padding: 6px 8px; border-bottom: 1px solid var(--border); font-size: 12px; }
.region-item:last-child { border-bottom: none; }
.region-tag { color: var(--accent); font-weight: 600; }
.region-coord { flex: 1; color: var(--text-muted); font-family: var(--mono); font-size: 11px; }
.action-bar { display: flex; justify-content: flex-end; padding-top: 12px; border-top: 1px solid var(--border); }
.outputs { margin-top: 10px; }
.output-line { display: flex; align-items: center; gap: 6px; font-size: 12px; color: var(--accent); cursor: pointer; padding: 4px 0; word-break: break-all; }
.output-line:hover { text-decoration: underline; }
.msg-ok, .msg-err { margin-top: 10px; }
</style>
