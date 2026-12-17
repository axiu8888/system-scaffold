<template>
  <pre class="sql-code hljs" :class="{ reverse }" v-html="highlighted"></pre>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import hljs from 'highlight.js/lib/core'
import sql from 'highlight.js/lib/languages/sql'

// 只注册 SQL 语言，避免整包体积
hljs.registerLanguage('sql', sql)

const props = withDefaults(defineProps<{
  code: string
  /** 深色反转样式（回滚 SQL 用） */
  reverse?: boolean
}>(), { reverse: false })

const highlighted = computed(() => {
  if (!props.code) return ''
  try {
    return hljs.highlight(props.code, { language: 'sql' }).value
  } catch {
    // 高亮失败时回退为转义后的纯文本
    return props.code.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
  }
})
</script>

<style>
/* 全局样式：highlight.js token 配色（github-dark 风格），深色底配浅色字保证可读 */
.sql-code.hljs {
  display: block;
  background: #0f172a;
  color: #e2e8f0;
  padding: 16px;
  border-radius: 8px;
  font-family: 'SFMono-Regular', Consolas, monospace;
  font-size: 12.5px;
  line-height: 1.7;
  overflow: auto;
  max-height: 380px;
  margin: 0;
  white-space: pre-wrap;
  word-break: break-word;
}
.sql-code.hljs .hljs-keyword,
.sql-code.hljs .hljs-literal { color: #ff7b72; }
.sql-code.hljs .hljs-string { color: #a5d6ff; }
.sql-code.hljs .hljs-number { color: #79c0ff; }
.sql-code.hljs .hljs-comment { color: #9aa7b8; font-style: italic; }
.sql-code.hljs .hljs-type,
.sql-code.hljs .hljs-built_in { color: #ffa657; }
.sql-code.hljs .hljs-operator,
.sql-code.hljs .hljs-punctuation { color: #c9d1d9; }
.sql-code.hljs .hljs-title,
.sql-code.hljs .hljs-name { color: #d2a8ff; }
.sql-code.hljs.reverse { background: #1e293b; }
</style>
