<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useCartStore } from '@/stores/cart'

const router = useRouter()
const authStore = useAuthStore()
const cart = useCartStore()
</script>

<template>
  <header class="app-header">
    <div class="header-inner">
      <div class="logo" @click="router.push('/')">
        <el-icon :size="24"><SimCard /></el-icon>
        <span class="logo-text">SIM卡交易</span>
      </div>

      <nav class="nav-links">
        <router-link to="/">首页</router-link>
        <router-link to="/cart" class="cart-link">
          购物车
          <el-badge v-if="cart.totalCount > 0" :value="cart.totalCount" class="cart-badge" />
        </router-link>
        <template v-if="authStore.isLoggedIn">
          <router-link to="/orders">我的订单</router-link>
          <router-link to="/profile">个人中心</router-link>
        </template>
      </nav>

      <div class="user-area">
        <template v-if="authStore.isLoggedIn && authStore.userInfo">
          <el-dropdown>
            <span class="user-info">
              {{ authStore.userInfo.phone }}
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item disabled>
                  {{ authStore.userInfo.kycStatus === 'VERIFIED' ? '已认证' : '未认证' }}
                </el-dropdown-item>
                <el-dropdown-item @click="authStore.logout(); router.push('/login')">
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <template v-else>
          <el-button type="primary" size="small" @click="router.push('/login')">登录</el-button>
          <el-button size="small" @click="router.push('/register')">注册</el-button>
        </template>
      </div>
    </div>
  </header>
</template>

<style scoped>
.app-header {
  height: 60px;
  background: white;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  position: sticky;
  top: 0;
  z-index: 100;
}
.header-inner {
  max-width: 1200px;
  margin: 0 auto;
  height: 100%;
  display: flex;
  align-items: center;
  padding: 0 20px;
}
.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: #409eff;
}
.logo-text {
  font-size: 18px;
  font-weight: 600;
}
.nav-links {
  margin-left: 32px;
  display: flex;
  gap: 16px;
}
.nav-links a {
  color: #333;
  text-decoration: none;
  font-size: 14px;
  padding: 4px 8px;
  border-radius: 4px;
  transition: color 0.2s;
}
.nav-links a:hover,
.nav-links a.router-link-active {
  color: #409eff;
}
.cart-link { position: relative; }
.cart-badge { position: absolute; top: -8px; right: -18px; }
.cart-badge :deep(.el-badge__content) { font-size: 10px; }
.user-area {
  margin-left: auto;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 4px;
  cursor: pointer;
  font-size: 14px;
  color: #333;
}
</style>
