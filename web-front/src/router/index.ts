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
