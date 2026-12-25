<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import type { ToolManifest } from '../../tools/core/types'
import AppIcon from '../components/AppIcon.vue'
import { toolIcon } from '../tool-icons'

const router = useRouter()
const tools = ref<ToolManifest[]>([])
const loading = ref(true)
const error = ref('')

onMounted(async () => {
  try { tools.value = await window.api.listTools() }
  catch (e: any) { error.value = e?.message || String(e) }
  finally { loading.value = false }
})

const grouped = computed(() => {
  const map = new Map<string, ToolManifest[]>()
  for (const t of tools.value) {
    if (!map.has(t.category)) map.set(t.category, [])
    map.get(t.category)!.push(t)
  }
  return [...map.entries()]
})
</script>

<template>
  <div class="overview">
    <div class="hero-band">
      <div class="hero-mark"><AppIcon name="tools" :size="22" /></div>
      <div class="hero-text">
        <h1>工具概览</h1>
        <p>共 {{ tools.length }} 个工具 · {{ grouped.length }} 个分类，界面与命令行共用同一套实现</p>
      </div>
      <div class="hero-accent"></div>
    </div>

    <div v-if="loading" class="state">正在加载工具…</div>
    <div v-else-if="error" class="msg-err">{{ error }}</div>

    <section v-for="[category, items] in grouped" :key="category" class="section">
      <h2 class="section-title"><span class="title-bar"></span>{{ category }}<span class="count">{{ items.length }}</span></h2>
      <div class="tool-list card">
        <div v-for="tool in items" :key="tool.id" class="tool-row" @click="router.push(`/tool/${tool.id}`)">
          <span class="tool-icon"><AppIcon :name="toolIcon(tool.id)" :size="17" /></span>
          <div class="tool-info">
            <div class="tool-name">{{ tool.name }}</div>
            <div class="tool-desc">{{ tool.description }}</div>
          </div>
          <code class="tool-command">{{ tool.id }}</code>
          <AppIcon name="chevron" :size="15" class="arrow" />
        </div>
      </div>
    </section>

    <div class="cli-note">
      <AppIcon name="play" :size="13" />
      <span>命令行入口：</span><code>npm run cli -- --help</code>
    </div>
  </div>
</template>

<style scoped>
.overview { max-width: 920px; padding: 24px 28px 40px; }
.hero-band {
  position: relative; overflow: hidden;
  display: flex; align-items: center; gap: 14px;
  padding: 20px 22px; border-radius: 8px;
  background: var(--gradient); color: #fff;
  box-shadow: 0 6px 20px rgba(79, 70, 229, .22);
}
.hero-mark {
  width: 44px; height: 44px; flex: none; border-radius: 10px;
  background: rgba(255, 255, 255, .16); border: 1px solid rgba(255, 255, 255, .25);
  display: inline-flex; align-items: center; justify-content: center;
}
.hero-text h1 { margin: 0 0 4px; font-size: 17px; font-weight: 600; }
.hero-text p { margin: 0; font-size: 12px; color: rgba(255, 255, 255, .82); }
.hero-accent {
  position: absolute; right: -40px; top: -60px; width: 180px; height: 180px;
  border-radius: 50%; background: rgba(255, 255, 255, .08); pointer-events: none;
}

.section { margin-top: 24px; }
.section-title {
  display: flex; align-items: center; gap: 8px;
  margin: 0 0 10px; font-size: 12px; font-weight: 600; color: var(--text-secondary);
}
.title-bar { width: 3px; height: 13px; border-radius: 2px; background: var(--brand); }
.count {
  padding: 1px 7px; border-radius: 10px; background: var(--brand-soft);
  color: var(--brand); font-size: 11px;
}
.tool-list { overflow: hidden; }
.tool-row {
  position: relative; display: flex; align-items: center; gap: 14px;
  padding: 12px 16px; cursor: pointer; border-bottom: 1px solid var(--border);
  transition: background .14s;
}
.tool-row:last-child { border-bottom: none; }
.tool-row:hover { background: var(--brand-soft); }
.tool-row:hover .arrow { color: var(--brand); transform: translateX(2px); }
.tool-icon {
  width: 34px; height: 34px; flex: none;
  display: inline-flex; align-items: center; justify-content: center;
  border-radius: 7px; color: var(--brand);
  background: var(--brand-soft); border: 1px solid var(--brand-border);
}
.tool-info { flex: 1; min-width: 0; }
.tool-name { font-size: 13px; font-weight: 600; margin-bottom: 3px; }
.tool-desc { font-size: 12px; color: var(--text-muted); line-height: 1.5; }
.tool-command {
  padding: 3px 8px; border-radius: 4px; background: #f0f2f8;
  color: var(--text-secondary); font-size: 11px; flex: none;
}
.arrow { color: #b9c2d6; flex: none; transition: color .14s, transform .14s; }
.cli-note {
  display: flex; align-items: center; gap: 7px;
  margin-top: 22px; font-size: 12px; color: var(--text-muted);
}
.cli-note code { color: var(--brand); background: var(--brand-soft); padding: 2px 7px; border-radius: 4px; }
</style>
