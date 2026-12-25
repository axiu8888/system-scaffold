<script setup lang="ts">
/**
 * 应用框架：浅色品牌侧边导航 + 顶栏 + 主工作区 + 浅色状态栏。
 * 外层固定，侧边栏与主内容各自内部滚动。
 */
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import type { ToolManifest } from '../tools/core/types'
import AppIcon from './components/AppIcon.vue'
import SettingsModal from './components/SettingsModal.vue'
import { toolIcon } from './tool-icons'

const router = useRouter()
const route = useRoute()
const tools = ref<ToolManifest[]>([])
const settingsOpen = ref(false)
const http = ref<Awaited<ReturnType<typeof window.api.httpStatus>> | null>(null)
let timer: ReturnType<typeof setInterval> | null = null

const grouped = computed(() => {
  const map = new Map<string, ToolManifest[]>()
  for (const t of tools.value) {
    if (!map.has(t.category)) map.set(t.category, [])
    map.get(t.category)!.push(t)
  }
  return [...map.entries()]
})

const pageTitle = computed(() =>
  tools.value.find((t) => `/tool/${t.id}` === route.path)?.name || '概览',
)

async function refreshStatus() {
  try { http.value = await window.api.httpStatus() } catch { http.value = null }
}

function onStatusChanged() { void refreshStatus() }

onMounted(async () => {
  try { tools.value = await window.api.listTools() } catch { /* 空菜单 */ }
  await refreshStatus()
  timer = setInterval(refreshStatus, 5000)
  window.addEventListener('http-status-changed', onStatusChanged)
})

onBeforeUnmount(() => {
  if (timer) clearInterval(timer)
  window.removeEventListener('http-status-changed', onStatusChanged)
})
</script>

<template>
  <div class="app-shell">
    <div class="app-body">
      <!-- 浅色品牌侧边导航 -->
      <aside class="sidebar">
        <div class="brand" @click="router.push('/')">
          <div class="brand-logo"><img src="/icon.png" alt="" /></div>
          <div class="brand-text">
            <strong>Electron 工具箱</strong>
            <span>桌面工具集</span>
          </div>
        </div>

        <nav class="nav">
          <div class="nav-item" :class="{ active: route.path === '/' }" @click="router.push('/')">
            <AppIcon name="home" :size="15" />
            <span>概览</span>
          </div>

          <div v-for="[category, items] in grouped" :key="category" class="nav-group">
            <div class="nav-group-title">{{ category }}</div>
            <div
              v-for="tool in items"
              :key="tool.id"
              class="nav-item"
              :class="{ active: route.path === `/tool/${tool.id}` }"
              @click="router.push(`/tool/${tool.id}`)"
            >
              <AppIcon :name="toolIcon(tool.id)" :size="15" />
              <span class="nav-label">{{ tool.name }}</span>
            </div>
          </div>
        </nav>

        <div class="sidebar-foot">
          <button class="nav-item nav-settings" @click="settingsOpen = true">
            <AppIcon name="settings" :size="15" />
            <span>设置</span>
          </button>
          <div class="service-mini">
            <span class="dot" :class="http?.running ? 'on' : 'off'" />
            <span>本地 HTTP 服务{{ http?.running ? '运行中' : '未启动' }}</span>
          </div>
        </div>
      </aside>

      <!-- 工作区 -->
      <div class="app-content">
        <header class="topbar">
          <div class="crumb">
            <span class="crumb-root">Electron 工具箱</span>
            <AppIcon name="chevron" :size="13" class="crumb-sep" />
            <span class="crumb-current">{{ pageTitle }}</span>
          </div>
          <button class="icon-btn" title="设置" @click="settingsOpen = true">
            <AppIcon name="settings" :size="16" />
          </button>
        </header>

        <main class="app-main"><router-view /></main>

        <footer class="statusbar">
          <span>{{ tools.length }} 个工具</span>
          <span class="status-right">
            <span class="dot" :class="http?.running ? 'on' : 'off'" />
            <span v-if="http?.running">HTTP {{ http.config.host }}:{{ http.config.port }}{{ http.config.pathPrefix }}</span>
            <span v-else>HTTP 服务未启动</span>
            <span class="sep">·</span>
            <span>v1.0.0</span>
          </span>
        </footer>
      </div>
    </div>

    <SettingsModal :open="settingsOpen" @close="settingsOpen = false" @changed="refreshStatus" />
  </div>
</template>

<style scoped>
/* 浅色品牌侧边栏 */
.sidebar {
  width: 224px; flex: none; display: flex; flex-direction: column;
  background: linear-gradient(180deg, var(--rail-bg-2) 0%, var(--rail-bg) 100%);
  border-right: 1px solid var(--rail-border);
  min-height: 0;
}
.brand {
  flex: none; height: 56px; display: flex; align-items: center; gap: 11px;
  padding: 0 16px; border-bottom: 1px solid var(--rail-border);
  cursor: pointer; user-select: none;
}
.brand-logo {
  width: 30px; height: 30px; border-radius: 7px; padding: 2px;
  background: var(--gradient); box-shadow: 0 2px 10px rgba(99, 102, 241, .45);
  display: flex; align-items: center; justify-content: center;
}
.brand-logo img { width: 100%; height: 100%; border-radius: 5px; }
.brand-text { display: flex; flex-direction: column; line-height: 1.35; }
.brand-text strong { font-size: 13px; color: #2d3860; font-weight: 600; }
.brand-text span { font-size: 11px; color: var(--rail-text-muted); }

.nav { flex: 1; overflow-y: auto; padding: 10px 10px; }
.nav-group { margin-top: 18px; }
.nav-group-title {
  font-size: 11px; font-weight: 600; color: var(--rail-text-muted);
  padding: 0 10px 7px; letter-spacing: .06em;
}
.nav-item {
  position: relative;
  display: flex; align-items: center; gap: 10px;
  height: 34px; padding: 0 10px; margin-bottom: 3px;
  border-radius: var(--radius); font-size: 13px;
  color: var(--rail-text); cursor: pointer; user-select: none;
  border: none; background: transparent; width: 100%; text-align: left;
  font-family: inherit; transition: background .14s, color .14s;
}
.nav-item:hover { background: var(--rail-hover); color: var(--rail-active-text); }
.nav-item.active {
  background: var(--rail-active); color: var(--rail-active-text); font-weight: 600;
}
.nav-item.active::before {
  content: ''; position: absolute; left: 0; top: 6px; bottom: 6px;
  width: 3px; border-radius: 0 3px 3px 0; background: var(--brand);
}
.nav-label { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }

.sidebar-foot { flex: none; border-top: 1px solid var(--rail-border); padding: 10px; }
.nav-settings { margin-bottom: 6px; }
.service-mini {
  display: flex; align-items: center; gap: 8px;
  padding: 6px 10px; font-size: 11px; color: var(--rail-text-muted);
}
.dot { width: 7px; height: 7px; border-radius: 50%; flex: none; }
.dot.on { background: #10b981; box-shadow: 0 0 0 3px rgba(16, 185, 129, .16); }
.dot.off { background: #aab4cf; }

/* 顶栏：白底 + 顶部品牌细线 */
.topbar {
  position: relative; flex: none; height: 46px;
  display: flex; align-items: center; justify-content: space-between;
  padding: 0 20px; background: var(--surface);
  border-bottom: 1px solid var(--border);
}
.topbar::before {
  content: ''; position: absolute; left: 0; right: 0; top: 0; height: 2px;
  background: var(--gradient);
}
.crumb { display: flex; align-items: center; gap: 7px; font-size: 13px; }
.crumb-root { color: var(--text-muted); }
.crumb-sep { color: #b9c2d6; }
.crumb-current { color: var(--text); font-weight: 600; }
.icon-btn {
  width: 28px; height: 28px; display: inline-flex; align-items: center; justify-content: center;
  border: none; border-radius: var(--radius); background: transparent; color: var(--text-secondary); cursor: pointer;
}
.icon-btn:hover { background: var(--brand-soft); color: var(--brand); }

/* 浅色状态栏 */
.statusbar {
  flex: none; height: 26px; display: flex; align-items: center; justify-content: space-between;
  padding: 0 16px; background: var(--surface-alt); color: var(--text-muted);
  border-top: 1px solid var(--border); font-size: 11px;
}
.status-right { display: inline-flex; align-items: center; gap: 6px; }
.sep { color: #b8c1d9; }
</style>
