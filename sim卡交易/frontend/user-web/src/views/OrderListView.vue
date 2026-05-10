<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getOrders, cancelOrder } from '@/api/order'
import type { OrderResponse } from '@/types'
import { OrderStatusLabels } from '@/types'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const orders = ref<OrderResponse[]>([])
const total = ref(0)
const page = ref(1)
const loading = ref(false)

onMounted(() => fetchOrders())

async function fetchOrders() {
  loading.value = true
  try {
    const res = await getOrders({ page: page.value, size: 10 })
    orders.value = res.data.data.items
    total.value = res.data.data.total
  } finally {
    loading.value = false
  }
}

function handleCancel(orderNo: string) {
  ElMessageBox.confirm('确定要取消该订单吗？', '提示', { type: 'warning' })
    .then(async () => {
      await cancelOrder(orderNo)
      ElMessage.success('订单已取消')
      fetchOrders()
    })
    .catch(() => {})
}
</script>

<template>
  <div class="order-list-page">
    <h2>我的订单</h2>
    <div v-if="orders.length === 0 && !loading" class="empty">
      <el-empty description="暂无订单">
        <el-button type="primary" @click="router.push('/')">去逛逛</el-button>
      </el-empty>
    </div>
    <div v-else class="order-list">
      <div v-for="order in orders" :key="order.orderNo" class="order-card" @click="router.push(`/orders/${order.orderNo}`)">
        <div class="order-header">
          <span class="order-no">订单号: {{ order.orderNo }}</span>
          <span class="order-status" :style="{ color: order.status === 'PENDING_PAYMENT' ? '#e74c3c' : '#67c23a' }">
            {{ OrderStatusLabels[order.status] || order.status }}
          </span>
        </div>
        <div class="order-body">
          <span class="order-amount">¥{{ order.totalAmount.toFixed(2) }}</span>
          <span class="order-date">{{ new Date(order.createdAt).toLocaleString('zh-CN') }}</span>
        </div>
        <div v-if="order.status === 'PENDING_PAYMENT'" class="order-actions" @click.stop>
          <el-button size="small" type="primary" @click="router.push(`/payment?orderNo=${order.orderNo}`)">去支付</el-button>
          <el-button size="small" @click="handleCancel(order.orderNo)">取消</el-button>
        </div>
      </div>
    </div>
    <el-pagination
      v-if="total > 10"
      v-model:current-page="page"
      :total="total"
      :page-size="10"
      layout="prev, pager, next"
      @current-change="fetchOrders"
      style="justify-content: center; margin-top: 20px"
    />
  </div>
</template>

<style scoped>
.order-list-page { max-width: 800px; margin: 0 auto; padding: 20px; }
.order-list-page h2 { margin-bottom: 20px; }
.empty { padding: 60px 0; }
.order-card { border: 1px solid #eee; border-radius: 8px; padding: 16px; margin-bottom: 12px; cursor: pointer; }
.order-card:hover { border-color: #1890ff; }
.order-header { display: flex; justify-content: space-between; margin-bottom: 8px; }
.order-no { font-size: 14px; color: #666; }
.order-status { font-weight: 600; }
.order-body { display: flex; justify-content: space-between; }
.order-amount { font-size: 18px; font-weight: 700; color: #e74c3c; }
.order-date { color: #999; font-size: 13px; }
.order-actions { margin-top: 12px; display: flex; gap: 8px; justify-content: flex-end; }
</style>
