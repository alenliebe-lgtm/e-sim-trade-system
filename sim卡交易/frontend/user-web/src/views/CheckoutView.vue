<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useCartStore } from '@/stores/cart'
import { createOrder } from '@/api/order'
import { createPayment } from '@/api/payment'
import { ElMessage } from 'element-plus'

const router = useRouter()
const cart = useCartStore()

const method = ref<'ALIPAY' | 'WECHAT'>('ALIPAY')
const submitting = ref(false)

const form = reactive({
  shippingName: '',
  shippingPhone: '',
  shippingAddress: '',
  remark: ''
})

async function submitOrder() {
  if (!form.shippingName || !form.shippingPhone || !form.shippingAddress) {
    ElMessage.warning('请填写收货信息')
    return
  }

  if (cart.checkedItems.length === 0) {
    ElMessage.warning('没有可下单的商品')
    return
  }

  submitting.value = true
  try {
    const orderRes = await createOrder({
      items: cart.checkedItems.map((item) => ({
        productId: item.productId,
        quantity: item.quantity
      })),
      ...form
    })

    const order = orderRes.data.data

    const payRes = await createPayment({
      orderId: order.id,
      orderNo: order.orderNo,
      amount: order.totalAmount,
      method: method.value
    })

    const payment = payRes.data.data
    cart.clearChecked()

    router.push({
      path: '/payment',
      query: {
        orderNo: order.orderNo,
        paymentNo: payment.paymentNo,
        amount: String(payment.amount),
        qrCodeUrl: payment.qrCodeUrl,
        method: payment.method
      }
    })
  } catch (err: any) {
    // error already handled by interceptor
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <div class="checkout-page">
    <h2>确认订单</h2>
    <div class="checkout-layout">
      <div class="section">
        <h3>收货信息</h3>
        <el-form :model="form" label-width="80px">
          <el-form-item label="收货人">
            <el-input v-model="form.shippingName" placeholder="请输入收货人姓名" />
          </el-form-item>
          <el-form-item label="手机号">
            <el-input v-model="form.shippingPhone" placeholder="请输入手机号" />
          </el-form-item>
          <el-form-item label="地址">
            <el-input v-model="form.shippingAddress" type="textarea" placeholder="请输入收货地址" />
          </el-form-item>
        </el-form>
      </div>

      <div class="section">
        <h3>商品明细</h3>
        <div v-for="item in cart.checkedItems" :key="item.productId" class="item-row">
          <span>{{ item.productName }} x{{ item.quantity }}</span>
          <span>¥{{ (item.price * item.quantity).toFixed(2) }}</span>
        </div>
        <div class="item-row total">
          <span>合计</span>
          <span>¥{{ cart.checkedTotal.toFixed(2) }}</span>
        </div>
      </div>

      <div class="section">
        <h3>支付方式</h3>
        <el-radio-group v-model="method">
          <el-radio value="ALIPAY">支付宝</el-radio>
          <el-radio value="WECHAT">微信支付</el-radio>
        </el-radio-group>
      </div>

      <el-button type="primary" size="large" :loading="submitting" @click="submitOrder">
        提交订单
      </el-button>
    </div>
  </div>
</template>

<style scoped>
.checkout-page { max-width: 800px; margin: 0 auto; padding: 20px; }
.checkout-layout { display: flex; flex-direction: column; gap: 24px; }
.section { padding: 20px; background: #fff; border-radius: 8px; border: 1px solid #eee; }
.section h3 { margin-bottom: 16px; }
.item-row { display: flex; justify-content: space-between; padding: 8px 0; border-bottom: 1px solid #f5f5f5; }
.item-row.total { font-size: 18px; font-weight: 700; color: #e74c3c; border-bottom: none; }
</style>
