<script setup lang="ts">
import { ref, computed, onMounted, onBeforeUnmount, watch } from 'vue'
import type { ToolManifest, ParamDef } from '../../tools/core/types'
import type { InvokeResult } from '../api'
import { invokeApi } from '../ipc'
import AppIcon from '../components/AppIcon.vue'
import ParamField from '../components/ParamField.vue'
import HttpServerStatus from '../components/HttpServerStatus.vue'
import PdfCropView from './PdfCropView.vue'
import { toolIcon } from '../tool-icons'

const props = defineProps<{ id: string }>()

const manifest = ref<ToolManifest | null>(null)
const loading = ref(true)
const loadError = ref('')
const form = ref<Record<string, any>>({})
const executing = ref(false)
const progress = ref(0)
const progressMsg = ref('')
const result = ref<InvokeResult | null>(null)
const statusRef = ref<InstanceType<typeof HttpServerStatus> | null>(null)
const error = ref('')

let offProgress: (() => void) | null = null

onMounted(async () => {
  offProgress = window.api.onProgress((p) => {
    progress.value = p.percent
    progressMsg.value = p.message || ''
  })
  try {
    const list = await window.api.listTools()
    const found = list.find((t) => t.id === props.id)
    if (!found) { loadError.value = `未找到工具：${props.id}`; return }
    manifest.value = found
    for (const p of found.params) {
      form.value[p.key] = p.type === 'tasks' ? [] : (p.default ?? '')
    }
  } catch (e: any) {
    loadError.value = e?.message || String(e)
  } finally {
    loading.value = false
  }
})

onBeforeUnmount(() => { offProgress?.() })

watch(() => props.id, () => {
  result.value = null
  error.value = ''
})

const isCustom = computed(() => manifest.value?.view === 'pdfCrop')

/** 按 group 把参数分组，保持定义顺序；无 group 的归入「基本」 */
const groupedParams = computed(() => {
  const groups: { name: string; params: ParamDef[] }[] = []
  if (!manifest.value) return groups
  for (const p of manifest.value.params) {
    const name = p.group || '基本'
    let g = groups.find((x) => x.name === name)
    if (!g) { g = { name, params: [] }; groups.push(g) }
    g.params.push(p)
  }
  return groups
})

function reveal(file: string) {
  window.api.reveal(file)
}

async function execute() {
  if (!manifest.value) return
  error.value = ''
  result.value = null
  for (const p of manifest.value.params) {
    if (p.required && (form.value[p.key] === '' || form.value[p.key] === undefined || form.value[p.key] === null)) {
      error.value = `请填写「${p.label}」`
      return
    }
  }
  executing.value = true
  progress.value = 0
  try {
    result.value = await invokeApi(manifest.value.id, { ...form.value })
    if (manifest.value.id === 'httpServer') {
      statusRef.value?.refresh()
      window.dispatchEvent(new Event('http-status-changed'))
    }
  } catch (e: any) {
    error.value = e?.message || String(e)
  } finally {
    executing.value = false
  }
}
</script>

<template>
  <div class="tool-page">
    <PdfCropView v-if="isCustom && manifest" :manifest="manifest" />

    <div v-else class="generic">
      <div class="page-head">
        <span class="head-icon"><AppIcon :name="toolIcon(id)" :size="18" /></span>
        <div>
          <h1>{{ manifest?.name || '工具' }}</h1>
          <p v-if="manifest">{{ manifest.description }}</p>
        </div>
      </div>

      <div v-if="loading" class="state">加载中…</div>
      <div v-else-if="loadError" class="msg-err">{{ loadError }}</div>
      <template v-else-if="manifest">
        <HttpServerStatus v-if="manifest.id === 'httpServer'" ref="statusRef" />

        <div class="form-card card">
          <section v-for="g in groupedParams" :key="g.name" class="param-group">
            <h2 class="group-title"><span class="title-bar"></span>{{ g.name }}</h2>
            <ParamField
              v-for="p in g.params"
              :key="p.key"
              :param="p"
              :model-value="form[p.key]"
              @update:model-value="form[p.key] = $event"
            />
          </section>

          <div class="action-bar">
            <button class="btn btn-primary" :disabled="executing" @click="execute">
              <AppIcon :name="executing ? 'stop' : 'play'" :size="14" />
              {{ executing ? '处理中…' : '执行' }}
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
      </template>
    </div>
  </div>
</template>

<style scoped>
.generic { max-width: 780px; padding: 24px 28px 40px; }
.page-head { display: flex; align-items: flex-start; gap: 13px; margin-bottom: 20px; }
.head-icon {
  width: 38px; height: 38px; flex: none; border-radius: 9px;
  display: inline-flex; align-items: center; justify-content: center;
  background: var(--gradient); color: #fff;
  box-shadow: 0 3px 10px rgba(79, 70, 229, .28);
}
.page-head h1 { margin: 0 0 4px; font-size: 18px; font-weight: 600; line-height: 1.3; }
.page-head p { margin: 0; font-size: 12px; color: var(--text-muted); line-height: 1.5; }
.form-card { padding: 20px 22px; }
.param-group { padding-bottom: 18px; margin-bottom: 18px; border-bottom: 1px solid var(--border); }
.param-group:last-of-type { border-bottom: none; margin-bottom: 0; }
.group-title { display: flex; align-items: center; gap: 8px; font-size: 12px; font-weight: 600; color: var(--text-secondary); margin: 0 0 14px; }
.title-bar { width: 3px; height: 13px; border-radius: 2px; background: var(--brand); }
.action-bar {
  display: flex; justify-content: flex-end;
  padding-top: 14px; margin-top: 4px; border-top: 1px solid var(--border);
}
.progress-wrap { margin-top: 14px; }
.outputs { margin-top: 12px; }
.output-line {
  display: flex; align-items: center; gap: 6px;
  font-size: 12px; color: var(--accent); cursor: pointer;
  padding: 4px 0; word-break: break-all;
}
.output-line:hover { text-decoration: underline; }
.msg-ok, .msg-err { margin-top: 12px; }
</style>
