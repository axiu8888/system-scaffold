<template>
  <div class="home">
    <section class="hero">
      <p class="eyebrow">System Scaffold</p>
      <h1>{{ brand.name }}</h1>
      <p class="lead">
        通用前端骨架：Vue 3 + TypeScript + Vite + Ant Design Vue 4。已预置登录、路由守卫、请求封装与用户状态，可按需添加业务页面。
      </p>
      <a-space>
        <a-button type="primary" size="large" @click="router.push('/login')">前往登录</a-button>
        <a-button size="large" @click="openApiDoc">接口文档</a-button>
      </a-space>
    </section>

    <section class="modes">
      <article v-for="item in modules" :key="item.title" class="mode-card">
        <h3>{{ item.title }}</h3>
        <p>{{ item.desc }}</p>
        <ul>
          <li v-for="point in item.points" :key="point">{{ point }}</li>
        </ul>
      </article>
    </section>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { brand } from '@/config/brand'

const router = useRouter()

function openApiDoc() {
  window.open('/api/swagger-ui.html', '_blank')
}

const modules = [
  {
    title: '认证与鉴权',
    desc: '登录页、JWT 存取、路由守卫与 401 统一处理。',
    points: ['登录 / 退出 / 用户信息', 'Bearer Token 自动注入', '公开路由与重定向'],
  },
  {
    title: '请求与状态',
    desc: 'axios 实例与 Pinia 用户状态，接口统一走 /api 代理。',
    points: ['统一响应与错误提示', 'Pinia store', 'Vite 开发代理 → 后端 8080'],
  },
  {
    title: '基础布局',
    desc: '顶栏 + 内容区 + 404 页，样式变量集中在 global.css。',
    points: ['BasicLayout', '首页 / 登录 / 异常页', '--app-* CSS 变量'],
  },
]
</script>

<style scoped>
.home {
  max-width: 1080px;
  margin: 0 auto;
}
.hero {
  padding: 28px 0 36px;
}
.eyebrow {
  margin: 0 0 8px;
  color: var(--app-accent);
  font-weight: 600;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  font-size: 12px;
}
h1 {
  margin: 0 0 12px;
  font-size: clamp(28px, 4vw, 40px);
}
.lead {
  max-width: 640px;
  margin: 0 0 24px;
  color: var(--app-muted);
  line-height: 1.6;
}
.modes {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 16px;
}
.mode-card {
  padding: 20px;
  background: var(--app-panel);
  border: 1px solid var(--app-line);
  border-radius: 14px;
}
.mode-card h3 {
  margin: 0 0 8px;
}
.mode-card p {
  margin: 0 0 12px;
  color: var(--app-muted);
  font-size: 14px;
  line-height: 1.5;
}
.mode-card ul {
  margin: 0;
  padding-left: 18px;
  color: var(--app-ink);
  font-size: 13px;
  line-height: 1.7;
}
</style>
