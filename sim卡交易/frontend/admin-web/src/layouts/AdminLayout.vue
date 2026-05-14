<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'

const router = useRouter()
const route = useRoute()
const adminInfo = ref<{ phone?: string } | null>(null)

const menuItems = [
  { index: 'dashboard', label: '控制台', icon: 'HomeFilled', path: '/' },
  { index: 'users', label: '用户管理', icon: 'UserFilled', path: '/users' },
  { index: 'products', label: '商品管理', icon: 'GoodsFilled', path: '/products' },
  { index: 'orders', label: '订单管理', icon: 'Document', path: '/orders' },
]

const activeMenu = ref('dashboard')

onMounted(() => {
  const token = localStorage.getItem('adminToken')
  const info = localStorage.getItem('adminInfo')
  if (!token) {
    router.push('/login')
    return
  }
  if (info) {
    try { adminInfo.value = JSON.parse(info) } catch {}
  }
  const current = menuItems.find((m) => route.path === m.path)
  if (current) activeMenu.value = current.index
})

function navigate(path: string) {
  router.push(path)
}

function handleLogout() {
  localStorage.removeItem('adminToken')
  localStorage.removeItem('adminInfo')
  router.push('/login')
}
</script>

<template>
  <div class="admin-layout">
    <aside class="sidebar">
      <div class="sidebar-logo">SIM卡管理</div>
      <el-menu :default-active="activeMenu" background-color="#304156" text-color="#bfcbd9" active-text-color="#409eff">
        <el-menu-item v-for="item in menuItems" :key="item.index" :index="item.index" @click="navigate(item.path)">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
        </el-menu-item>
      </el-menu>
    </aside>

    <div class="main-area">
      <header class="topbar">
        <span>{{ adminInfo?.phone || '管理员' }}</span>
        <el-button text @click="handleLogout">退出</el-button>
      </header>
      <main class="content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<style scoped>
.admin-layout { display: flex; min-height: 100vh; }
.sidebar { width: 220px; background: #304156; flex-shrink: 0; }
.sidebar-logo {
  height: 60px; display: flex; align-items: center; justify-content: center;
  color: white; font-size: 16px; font-weight: 600;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}
.main-area { flex: 1; display: flex; flex-direction: column; }
.topbar {
  height: 60px; background: white; display: flex; align-items: center; justify-content: flex-end;
  padding: 0 24px; gap: 16px; box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
}
.content { flex: 1; padding: 24px; }
</style>
