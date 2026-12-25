<script setup lang="ts">
/**
 * 导出任务表格：一行 = 一条「来源 → 保存文件地址」映射。
 * 可增删行、批量；来源与保存地址均支持浏览选择。
 */
import type { ExportTask } from '../../tools/pdf-print/sources'
import AppIcon from './AppIcon.vue'

const props = defineProps<{ modelValue: ExportTask[] }>()
const emit = defineEmits<{ 'update:modelValue': [value: ExportTask[]] }>()

function rows(): ExportTask[] {
  return Array.isArray(props.modelValue) ? props.modelValue : []
}

function update(index: number, key: keyof ExportTask, value: string) {
  emit('update:modelValue', rows().map((r, i) => (i === index ? { ...r, [key]: value } : r)))
}

function addRow() {
  emit('update:modelValue', [...rows(), { source: '', output: '' }])
}

function removeRow(index: number) {
  emit('update:modelValue', rows().filter((_, i) => i !== index))
}

async function pickSource(index: number) {
  const path = await window.api.openFile({
    title: '选择来源文件（PDF / HTML）',
    filters: [{ name: 'PDF 或网页', extensions: ['pdf', 'html', 'htm'] }],
  })
  if (path) update(index, 'source', path)
}

async function pickOutput(index: number) {
  const path = await window.api.saveFile({
    title: '选择保存位置',
    defaultPath: '导出.pdf',
    filters: [{ name: 'PDF 文件', extensions: ['pdf'] }],
  })
  if (path) update(index, 'output', path)
}
</script>

<template>
  <div class="task-table">
    <div class="task-head">
      <span>来源（本地路径 / http(s) 网址）</span>
      <span>保存文件地址</span>
      <span class="op-col">操作</span>
    </div>

    <div v-for="(row, i) in rows()" :key="i" class="task-row">
      <div class="cell">
        <input
          class="cell-input"
          placeholder="如 D:\a.pdf 或 https://example.com/report"
          :value="row.source"
          @input="update(i, 'source', ($event.target as HTMLInputElement).value)"
        />
        <button class="mini-btn" title="浏览选择本地文件" @click="pickSource(i)">浏览</button>
      </div>
      <div class="cell">
        <input
          class="cell-input"
          placeholder="如 D:\导出\a.pdf"
          :value="row.output"
          @input="update(i, 'output', ($event.target as HTMLInputElement).value)"
        />
        <button class="mini-btn" title="选择保存位置" @click="pickOutput(i)">浏览</button>
      </div>
      <div class="op-col">
        <button class="mini-btn danger" title="删除这一行" @click="removeRow(i)"><AppIcon name="trash" :size="13" /></button>
      </div>
    </div>

    <div v-if="rows().length === 0" class="empty-tip">暂无任务，点击下方「添加一行」开始配置</div>

    <div class="task-foot">
      <span class="count">共 {{ rows().length }} 条</span>
      <button class="btn btn-sm" @click="addRow"><AppIcon name="plus" :size="13" /> 添加一行</button>
    </div>
  </div>
</template>

<style scoped>
.task-table { border: 1px solid var(--border-strong); border-radius: var(--radius); overflow: hidden; }
.task-head, .task-row { display: grid; grid-template-columns: 1fr 1fr 44px; align-items: center; }
.task-head {
  background: var(--surface-alt); font-size: 12px; color: var(--text-secondary);
  font-weight: 600; padding: 8px 10px; gap: 10px; border-bottom: 1px solid var(--border);
}
.task-row { padding: 7px 10px; gap: 10px; border-bottom: 1px solid var(--border); }
.task-row:last-of-type { border-bottom: none; }
.task-row:hover { background: var(--surface-alt); }
.cell { display: flex; gap: 6px; align-items: center; min-width: 0; }
.op-col { display: flex; justify-content: center; }
.cell-input {
  flex: 1; min-width: 0; height: 30px; padding: 0 8px;
  border: 1px solid var(--border-strong); border-radius: var(--radius);
  font-size: 12px; color: var(--text); background: var(--surface); font-family: inherit;
}
.cell-input:focus { outline: none; border-color: var(--accent); box-shadow: 0 0 0 2px rgba(37, 99, 235, .13); }
.mini-btn {
  flex: none; height: 30px; padding: 0 9px;
  border: 1px solid var(--border-strong); border-radius: var(--radius);
  background: var(--surface); color: var(--text-secondary);
  font-size: 12px; font-family: inherit; cursor: pointer;
  display: inline-flex; align-items: center; justify-content: center;
}
.mini-btn:hover { border-color: var(--accent); color: var(--accent); }
.mini-btn.danger:hover { border-color: #f0a8a8; color: var(--danger); }
.empty-tip { padding: 22px; text-align: center; color: var(--text-muted); font-size: 12px; }
.task-foot {
  display: flex; align-items: center; justify-content: space-between;
  padding: 8px 10px; background: var(--surface-alt); border-top: 1px solid var(--border);
}
.count { font-size: 12px; color: var(--text-muted); }
</style>
