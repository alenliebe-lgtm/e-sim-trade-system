import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/login',
      name: 'admin-login',
      component: () => import('@/views/LoginView.vue')
    },
    {
      path: '/',
      name: 'admin-dashboard',
      component: () => import('@/views/DashboardView.vue')
    }
  ]
})

export default router
