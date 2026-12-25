<script setup lang="ts">
import type { ParamDef } from '../../tools/core/types'
import TaskTable from './TaskTable.vue'
import AppIcon from './AppIcon.vue'
import type { ExportTask } from '../../tools/pdf-print/sources'

const props = defineProps<{ param: ParamDef; modelValue: any }>()
const emit = defineEmits<{ 'update:modelValue': [value: any] }>()

function set(value: any) {
  emit('update:modelValue', value)
}

async function pickFile() {
  const ext = props.param.accept
    ? [{ name: '支持的文件', extensions: [props.param.accept.replace(/^\./, '')] }]
    : undefined
  const path = await window.api.openFile({ title: `选择${props.param.label}`, filters: ext })
  if (path) set(path)
}

async function pickDir() {
  const dir = await window.api.openDir()
  if (dir) set(dir)
}
</script>

<template>
  <div class="field">
    <label class="field-label">{{ param.label }}<span v-if="param.required" class="req">*</span></label>

    <label v-if="param.type === 'boolean'" class="check">
      <input type="checkbox" :checked="!!modelValue" @change="set(($event.target as HTMLInputElement).checked)" />
      <span>{{ modelValue ? '已开启' : '未开启' }}</span>
    </label>

    <select
      v-else-if="param.type === 'select'"
      class="field-select"
      :value="modelValue"
      @change="set(($event.target as HTMLSelectElement).value)"
    >
      <option v-for="opt in param.options" :key="String(opt.value)" :value="opt.value">{{ opt.label }}</option>
    </select>

    <div v-else-if="param.type === 'file'" class="field-file">
      <input
        class="field-input"
        :placeholder="param.placeholder || '文件路径'"
        :value="modelValue ?? ''"
        @input="set(($event.target as HTMLInputElement).value)"
      />
      <button class="btn btn-sm" @click="pickFile"><AppIcon name="folder" :size="13" /> 浏览</button>
    </div>

    <div v-else-if="param.type === 'dir'" class="field-file">
      <input
        class="field-input"
        placeholder="输出目录（留空使用默认）"
        :value="modelValue ?? ''"
        @input="set(($event.target as HTMLInputElement).value)"
      />
      <button class="btn btn-sm" @click="pickDir"><AppIcon name="folder" :size="13" /> 浏览</button>
    </div>

    <input
      v-else-if="param.type === 'number'"
      class="field-input"
      type="number"
      :min="param.min" :max="param.max" :step="param.step"
      :value="modelValue ?? ''"
      @input="set(Number(($event.target as HTMLInputElement).value))"
    />

    <TaskTable
      v-else-if="param.type === 'tasks'"
      :model-value="(modelValue as ExportTask[]) || []"
      @update:model-value="set($event)"
    />

    <textarea
      v-else-if="param.type === 'textarea'"
      class="field-input field-textarea"
      rows="5"
      :placeholder="param.placeholder || ''"
      :value="modelValue ?? ''"
      @input="set(($event.target as HTMLTextAreaElement).value)"
    ></textarea>

    <input
      v-else
      class="field-input"
      :placeholder="param.placeholder || ''"
      :value="modelValue ?? ''"
      @input="set(($event.target as HTMLInputElement).value)"
    />

    <div v-if="param.description" class="field-desc">{{ param.description }}</div>
  </div>
</template>

<style scoped>
.field-textarea { font-family: inherit; }
</style>
