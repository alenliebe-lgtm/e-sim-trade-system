<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getOrderDetail, cancelOrder } from '@/api/order'
import { createPayment } from '@/api/payment'
import type { OrderDetailResponse } from '@/types'
import { OrderStatusLabels } from '@/types'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const orderNo = route.params.orderNo as string

const order = ref<OrderDetailResponse | null>(null)
const loading = ref(true)

onMounted(async () => {
  try {
    const res = await getOrderDetail(orderNo)
    order.value = res.data.data
  } finally {
    loading.value = false
  }
})

async function goPay() {
  if (!order.value) return
  try {
    const payRes = await createPayment({
      orderId: order.value.id,
      orderNo: order.value.orderNo,
      amount: order.value.totalAmount,
      method: 'ALIPAY'
    })
    const pay = payRes.data.data
    router.push({
      path: '/payment',
      query: {
        orderNo: order.value.orderNo,
        paymentNo: pay.paymentNo,
        amount: String(pay.amount),
        qrCodeUrl: pay.qrCodeUrl,
        method: pay.method
      }
    })
  } catch {}
}

function handleCancel() {
  ElMessageBox.confirm('确定要取消该订单吗？', '提示', { type: 'warning' })
    .then(async () => {
      await cancelOrder(orderNo)
      ElMessage.success('订单已取消')
      const res = await getOrderDetail(orderNo)
      order.value = res.data.data
    })
    .catch(() => {})
}
</script>

<template>
  <div class="order-detail-page">
    <h2>订单详情</h2>
    <div v-if="loading" v-loading="loading" style="min-height: 200px" />
    <div v-else-if="order" class="detail-card">
      <div class="status-bar">
        <span>{{ OrderStatusLabels[order.status] || order.status }}</span>
      </div>
      <div class="info-row"><span>订单号</span><span>{{ order.orderNo }}</span></div>
      <div class="info-row"><span>下单时间</span><span>{{ new Date(order.createdAt).toLocaleString('zh-CN') }}</span></div>
      <div class="info-row"><span>总金额</span><span class="price">¥{{ order.totalAmount.toFixed(2) }}</span></div>
      <div class="info-row"><span>收货人</span><span>{{ order.shippingName }}</span></div>
      <div class="info-row"><span>手机号</span><span>{{ order.shippingPhone }}</span></div>
      <div class="info-row"><span>地址</span><span>{{ order.shippingAddress }}</span></div>
      <div v-if="order.remark" class="info-row"><span>备注</span><span>{{ order.remark }}</span></div>

      <h4 style="margin-top: 20px">商品明细</h4>
      <div v-for="item in order.items" :key="item.id" class="item-row">
        <span>{{ item.productName }} x{{ item.quantity }}</span>
        <span>¥{{ item.subtotal.toFixed(2) }}</span>
      </div>

      <div v-if="order.status === 'PENDING_PAYMENT'" class="action-bar">
        <el-button type="primary" @click="goPay">去支付</el-button>
        <el-button @click="handleCancel">取消订单</el-button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.order-detail-page { max-width: 800px; margin: 0 auto; padding: 20px; }
.detail-card { background: #fff; border-radius: 8px; border: 1px solid #eee; padding: 24px; }
.status-bar { font-size: 20px; font-weight: 700; color: #67c23a; margin-bottom: 20px; padding-bottom: 16px; border-bottom: 1px solid #eee; }
.info-row { display: flex; justify-content: space-between; padding: 10px 0; border-bottom: 1px solid #f5f5f5; }
.info-row span:first-child { color: #999; }
.price { color: #e74c3c; font-weight: 700; }
.item-row { display: flex; justify-content: space-between; padding: 8px 0; }
.action-bar { margin-top: 20px; display: flex; gap: 12px; justify-content: center; }
</style>
