import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import BasicLayout from '@/layouts/BasicLayout.vue'
import BlankLayout from '@/layouts/BlankLayout.vue'

export const constantRoutes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/Login.vue'),
    meta: { title: '登录', public: true },
  },
  {
    path: '/',
    name: 'Root',
    component: BasicLayout,
    redirect: '/dashboard/workplace',
    children: [
      {
        path: 'dashboard/workplace',
        name: 'Workplace',
        component: () => import('@/views/dashboard/Workplace.vue'),
        meta: { title: '工作台' },
      },
      {
        path: 'video/:fileId',
        name: 'FileVideo',
        component: () => import('@/filedesk/views/VideoView.vue'),
        meta: { title: '视频', hidden: true },
      },
      {
        path: 'epub/:fileId',
        name: 'FileEpub',
        component: () => import('@/filedesk/views/EpubView.vue'),
        meta: { title: 'EPUB', hidden: true },
      },
      {
        path: 'pdf/:fileId',
        name: 'FilePdf',
        component: () => import('@/filedesk/views/PdfView.vue'),
        meta: { title: 'PDF', hidden: true },
      },
    ],
  },
  {
    path: '/blank',
    name: 'Blank',
    component: BlankLayout,
    meta: { hidden: true },
    children: [],
  },
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: constantRoutes,
  scrollBehavior: () => ({ left: 0, top: 0 }),
})

export default router
