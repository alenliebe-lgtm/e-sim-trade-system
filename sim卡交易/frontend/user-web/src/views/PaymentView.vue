<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getPayment } from '@/api/payment'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()

const orderNo = route.query.orderNo as string
const paymentNo = route.query.paymentNo as string
const amount = route.query.amount as string
const qrCodeUrl = route.query.qrCodeUrl as string
const method = route.query.method as string

const status = ref<'PENDING' | 'SUCCESS' | 'FAILED'>('PENDING')
const countdown = ref(300) // 5 minutes
let pollTimer: ReturnType<typeof setInterval> | null = null
let countdownTimer: ReturnType<typeof setInterval> | null = null

onMounted(() => {
  countdownTimer = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0) closeOrder()
  }, 1000)

  pollTimer = setInterval(async () => {
    try {
      const res = await getPayment(paymentNo)
      const pay = res.data.data
      if (pay.status === 'SUCCESS') {
        status.value = 'SUCCESS'
        clearAllTimers()
        ElMessage.success('支付成功')
        setTimeout(() => router.push({ path: '/orders', query: { orderNo } }), 2000)
      }
    } catch {}
  }, 3000)
})

onUnmounted(() => clearAllTimers())

function clearAllTimers() {
  if (pollTimer) clearInterval(pollTimer)
  if (countdownTimer) clearInterval(countdownTimer)
}

function closeOrder() {
  clearAllTimers()
  status.value = 'FAILED'
}

function formatTime(sec: number) {
  const m = Math.floor(sec / 60)
  const s = sec % 60
  return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`
}
</script>

<template>
  <div class="payment-page">
    <div v-if="status === 'PENDING'" class="payment-content">
      <h2>请使用{{ method === 'ALIPAY' ? '支付宝' : '微信' }}扫码支付</h2>
      <p class="amount">¥{{ Number(amount).toFixed(2) }}</p>
      <div class="qr-code">
        <img :src="qrCodeUrl" alt="支付二维码" width="240" height="240" />
      </div>
      <p class="countdown">支付剩余 <span>{{ formatTime(countdown) }}</span></p>
      <p class="order-no">订单号：{{ orderNo }}</p>
      <el-button type="primary" @click="router.push('/orders')">查看订单</el-button>
    </div>
    <div v-else-if="status === 'SUCCESS'" class="payment-success">
      <el-icon :size="64" color="#67c23a"><svg viewBox="0 0 1024 1024" width="64" height="64"><path fill="#67c23a" d="M512 64a448 448 0 1 1 0 896 448 448 0 0 1 0-896z m-55 606L298 511l45-45 114 113 226-226 45 45-271 272z"/></svg></el-icon>
      <h2>支付成功</h2>
      <el-button type="primary" @click="router.push('/orders')">查看订单</el-button>
    </div>
    <div v-else class="payment-failed">
      <h2>支付超时</h2>
      <p>订单已自动取消</p>
      <el-button @click="router.push('/')">返回首页</el-button>
    </div>
  </div>
</template>

<style scoped>
.payment-page { max-width: 500px; margin: 0 auto; padding: 40px 20px; text-align: center; }
.amount { font-size: 28px; font-weight: 700; color: #e74c3c; margin: 12px 0; }
.qr-code { margin: 24px 0; padding: 16px; border: 1px solid #eee; border-radius: 8px; display: inline-block; }
.countdown { color: #999; }
.countdown span { color: #e74c3c; font-weight: 600; }
.order-no { color: #666; margin-bottom: 16px; font-size: 14px; }
.payment-success h2, .payment-failed h2 { margin: 16px 0; }
</style>
