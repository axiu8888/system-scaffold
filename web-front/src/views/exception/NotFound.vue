<template>
  <div class="not-found">
    <h2>页面不存在</h2>
    <a-button type="primary" @click="$router.push('/')">回首页</a-button>
  </div>
</template>

<style scoped>
.not-found {
  min-height: 60vh;
  display: grid;
  place-content: center;
  gap: 16px;
  text-align: center;
}
</style>
