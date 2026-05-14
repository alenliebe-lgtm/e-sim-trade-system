import { createRouter, createWebHistory } from 'vue-router'
import AdminLayout from '@/layouts/AdminLayout.vue'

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
      component: AdminLayout,
      children: [
        { path: '', name: 'admin-dashboard', component: () => import('@/views/AdminDashboard.vue') },
        { path: 'users', name: 'admin-users', component: () => import('@/views/AdminUsers.vue') },
        { path: 'products', name: 'admin-products', component: () => import('@/views/AdminProducts.vue') },
        { path: 'orders', name: 'admin-orders', component: () => import('@/views/AdminOrders.vue') },
      ]
    }
  ]
})

export default router
