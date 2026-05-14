<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getUsers } from '@/api/user'
import { getProducts } from '@/api/product'
import { getOrders } from '@/api/order'

const stats = ref({ users: 0, products: 0, orders: 0 })

onMounted(async () => {
  try {
    const [u, p, o] = await Promise.all([
      getUsers({ page: 1, size: 1 }),
      getProducts({ page: 1, size: 1 }),
      getOrders({ page: 1, size: 1 }),
    ])
    stats.value = {
      users: u.data.data.total,
      products: p.data.data.total,
      orders: o.data.data.total,
    }
  } catch {}
})
</script>

<template>
  <div class="dashboard">
    <h2>控制台</h2>
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="8">
        <el-card shadow="hover">
          <div class="stat-item">
            <span class="stat-value">{{ stats.users }}</span>
            <span class="stat-label">用户总数</span>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <div class="stat-item">
            <span class="stat-value">{{ stats.products }}</span>
            <span class="stat-label">商品总数</span>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <div class="stat-item">
            <span class="stat-value">{{ stats.orders }}</span>
            <span class="stat-label">订单总数</span>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.stat-item { text-align: center; padding: 16px; }
.stat-value { font-size: 32px; font-weight: 700; color: #409eff; display: block; }
.stat-label { color: #999; margin-top: 8px; }
</style>
