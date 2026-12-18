import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/login/Login.vue'),
      meta: { public: true },
    },
    {
      path: '/',
      component: () => import('@/layouts/BasicLayout.vue'),
      children: [
        {
          path: '',
          name: 'Home',
          component: () => import('@/views/home/Home.vue'),
          meta: { title: '首页' },
        },
        {
          path: 'patient',
          name: 'Patient',
          component: () => import('@/views/patient/PatientList.vue'),
          meta: { title: '患者管理' },
        },
        {
          // 逻辑菜单通用数据页：配置生成的动态菜单统一走这里
          path: 'logic/:code',
          name: 'LogicDataView',
          component: () => import('@/views/logic/LogicDataView.vue'),
          // 标题由顶栏从后端下发菜单名称动态取（如「设备管理」），此处不写死
        },
        {
          // Tab 容器页：菜单管理里 tabgroup 类型菜单统一走这里，按 id 从菜单树取 Tab 配置
          path: 'tab-group/:id',
          name: 'TabGroupView',
          component: () => import('@/views/system/TabGroupView.vue'),
        },
      ],
    },
    {
      path: '/:pathMatch(.*)*',
      name: 'NotFound',
      component: () => import('@/views/exception/NotFound.vue'),
      meta: { public: true },
    },
  ],
})

export default router
