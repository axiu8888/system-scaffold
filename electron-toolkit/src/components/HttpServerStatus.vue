<script setup lang="ts">
import { ref, onMounted } from 'vue'
import AppIcon from './AppIcon.vue'

const status = ref<Awaited<ReturnType<typeof window.api.httpStatus>> | null>(null)

async function refresh() {
  try { status.value = await window.api.httpStatus() } catch { status.value = null }
}

onMounted(refresh)
defineExpose({ refresh })
</script>

<template>
  <div class="http-status card" v-if="status">
    <div class="status-row">
      <span class="dot" :class="status.running ? 'on' : 'off'" />
      <strong>{{ status.running ? '服务运行中' : '服务未启动' }}</strong>
      <span v-if="status.running" class="url">
        http://{{ status.config.host }}:{{ status.config.port }}{{ status.config.pathPrefix }}/
      </span>
      <AppIcon v-if="status.error" name="close" :size="14" class="err-icon" />
    </div>
    <div class="meta">
      配置文件：<code>{{ status.configPath }}</code>
      <span class="sep">·</span>
      启动时自动启用：{{ status.config.enabled ? '是' : '否' }}
    </div>
    <div v-if="status.error" class="err">启动失败：{{ status.error }}</div>
  </div>
</template>

<style scoped>
.http-status { padding: 10px 14px; margin-bottom: 16px; background: linear-gradient(90deg, var(--brand-soft) 0%, var(--surface-alt) 60%); border-left: 3px solid var(--brand); }
.status-row { display: flex; align-items: center; gap: 8px; font-size: 13px; }
.dot { width: 7px; height: 7px; border-radius: 50%; }
.dot.on { background: #16a34a; }
.dot.off { background: #b6bdc9; }
.url { color: var(--accent); font-family: var(--mono); font-size: 12px; }
.err-icon { color: var(--danger); }
.meta { margin-top: 6px; font-size: 11px; color: var(--text-muted); }
.meta code { color: var(--text-secondary); }
.sep { margin: 0 6px; }
.err { margin-top: 6px; color: var(--danger); font-size: 12px; }
</style>
