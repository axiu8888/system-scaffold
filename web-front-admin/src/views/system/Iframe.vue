<template>
  <div class="iframe-page">
    <a-empty v-if="!frameSrc" description="未配置外链地址" />
    <iframe v-else :src="frameSrc" class="iframe-frame" frameborder="0" allowfullscreen />
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()

const frameSrc = computed(() => {
  const fromMeta = route.meta?.frameSrc
  if (typeof fromMeta === 'string' && fromMeta) return fromMeta
  const fromQuery = route.query.url
  if (typeof fromQuery === 'string' && fromQuery) return fromQuery
  return ''
})
</script>

<style scoped>
.iframe-page {
  height: calc(100vh - 160px);
  min-height: 400px;
}
.iframe-frame {
  width: 100%;
  height: 100%;
  border: 0;
  background: #fff;
}
</style>
