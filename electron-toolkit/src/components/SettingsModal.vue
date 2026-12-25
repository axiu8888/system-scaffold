<script setup lang="ts">
/**
 * 设置弹窗：配置本地 HTTP 服务。
 * 保存走 httpServer 工具的 saveConfig 动作，与工具页/CLI/HTTP 接口共用同一份逻辑。
 */
import { ref, watch } from 'vue'
import { invokeApi } from '../ipc'
import AppIcon from './AppIcon.vue'

const props = defineProps<{ open: boolean }>()
const emit = defineEmits<{ close: []; changed: [] }>()

const form = ref({ enabled: false, host: '0.0.0.0', port: 18080, pathPrefix: '/api' })
const configPath = ref('')
const running = ref(false)
const saving = ref(false)
const message = ref('')
const error = ref('')

watch(() => props.open, async (v) => {
  if (!v) return
  message.value = ''
  error.value = ''
  try {
    const st = await window.api.httpStatus()
    configPath.value = st.configPath
    running.value = st.running
    form.value = { ...st.config }
  } catch (e: any) {
    error.value = e?.message || String(e)
  }
})

async function save() {
  saving.value = true
  error.value = ''
  message.value = ''
  try {
    const res = await invokeApi('httpServer', { action: 'saveConfig', ...form.value })
    message.value = res.message
    const st = await window.api.httpStatus()
    running.value = st.running
    form.value = { ...st.config }
    emit('changed')
  } catch (e: any) {
    error.value = e?.message || String(e)
  } finally {
    saving.value = false
  }
}

async function revealConfig() {
  if (configPath.value) await window.api.reveal(configPath.value)
}
</script>

<template>
  <div v-if="open" class="modal-mask" @click.self="emit('close')">
    <div class="modal-shell">
      <div class="modal-head">
        <div class="head-title"><AppIcon name="settings" :size="15" /> 设置 · 本地 HTTP 服务</div>
        <button class="icon-btn" @click="emit('close')" title="关闭"><AppIcon name="close" :size="15" /></button>
      </div>

      <div class="modal-body">
        <div class="status-line">
          <span class="dot" :class="running ? 'on' : 'off'" />
          <span>{{ running ? '服务运行中' : '服务未启动' }}</span>
          <span v-if="running" class="url">http://{{ form.host }}:{{ form.port }}{{ form.pathPrefix }}/</span>
        </div>

        <label class="row">
          <span class="row-label">启动时自动启用</span>
          <input type="checkbox" v-model="form.enabled" />
        </label>
        <label class="row">
          <span class="row-label">监听地址</span>
          <input v-model="form.host" placeholder="0.0.0.0" />
        </label>
        <label class="row">
          <span class="row-label">监听端口</span>
          <input type="number" v-model.number="form.port" min="1" max="65535" />
        </label>
        <label class="row">
          <span class="row-label">路径前缀</span>
          <input v-model="form.pathPrefix" placeholder="/api，留空为根路径" />
        </label>

        <div class="config-path">
          <span>配置文件：<code>{{ configPath }}</code></span>
          <button class="link-btn" @click="revealConfig">打开</button>
        </div>

        <div v-if="message" class="msg-ok">{{ message }}</div>
        <div v-if="error" class="msg-err">{{ error }}</div>
      </div>

      <div class="modal-foot">
        <button class="btn btn-sm" @click="emit('close')">关闭</button>
        <button class="btn btn-primary btn-sm" :disabled="saving" @click="save">
          <AppIcon name="save" :size="14" /> {{ saving ? '保存中…' : '保存配置' }}
        </button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.modal-mask {
  position: fixed; inset: 0; z-index: 99;
  background: rgba(15, 23, 42, .35);
  display: flex; align-items: center; justify-content: center;
}
.modal-shell {
  width: 480px; max-width: calc(100vw - 40px); max-height: calc(100vh - 60px);
  display: flex; flex-direction: column;
  background: var(--surface); border: 1px solid var(--border);
  border-radius: 8px; box-shadow: 0 16px 44px rgba(15, 23, 42, .24);
  overflow: hidden;
}
.modal-head {
  position: relative; flex: none; height: 46px;
  display: flex; align-items: center; justify-content: space-between;
  padding: 0 16px; border-bottom: 1px solid var(--border); background: var(--surface-alt);
}
.modal-head::before {
  content: ''; position: absolute; left: 0; right: 0; top: 0; height: 3px; background: var(--gradient);
}
.head-title { display: inline-flex; align-items: center; gap: 8px; font-size: 14px; font-weight: 600; }
.icon-btn {
  width: 26px; height: 26px; display: inline-flex; align-items: center; justify-content: center;
  border: none; border-radius: var(--radius); background: transparent; color: var(--text-muted); cursor: pointer;
}
.icon-btn:hover { background: #eef0f4; color: var(--text); }
.modal-body { flex: 1; overflow-y: auto; padding: 16px; }
.modal-foot {
  flex: none; display: flex; justify-content: flex-end; gap: 8px;
  padding: 10px 16px; border-top: 1px solid var(--border); background: var(--surface-alt);
}
.status-line {
  display: flex; align-items: center; gap: 8px; font-size: 12px;
  padding: 8px 10px; background: var(--surface-alt); border: 1px solid var(--border);
  border-radius: var(--radius); margin-bottom: 16px;
}
.dot { width: 7px; height: 7px; border-radius: 50%; }
.dot.on { background: #16a34a; }
.dot.off { background: #b6bdc9; }
.url { margin-left: auto; color: var(--accent); font-family: var(--mono); font-size: 11px; }
.row { display: flex; align-items: center; gap: 12px; margin-bottom: 12px; font-size: 13px; }
.row-label { width: 120px; flex: none; color: var(--text-secondary); }
.row input[type='text'], .row input[type='number'], .row input:not([type]) {
  flex: 1; height: 32px; padding: 0 10px; border: 1px solid var(--border-strong);
  border-radius: var(--radius); font-size: 13px; font-family: inherit;
}
.row input:focus { outline: none; border-color: var(--accent); box-shadow: 0 0 0 2px rgba(37, 99, 235, .13); }
.row input[type='checkbox'] { width: 15px; height: 15px; accent-color: var(--accent); margin-right: auto; }
.config-path {
  display: flex; align-items: center; justify-content: space-between; gap: 10px;
  margin-top: 16px; padding: 8px 10px; background: var(--surface-alt);
  border: 1px solid var(--border); border-radius: var(--radius);
  font-size: 12px; color: var(--text-muted);
}
.config-path code { color: var(--text-secondary); word-break: break-all; }
.link-btn { flex: none; border: none; background: transparent; color: var(--accent); cursor: pointer; font-size: 12px; }
.msg-ok, .msg-err { margin-top: 12px; }
</style>
