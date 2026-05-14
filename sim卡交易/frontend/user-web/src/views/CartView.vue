<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useCartStore } from '@/stores/cart'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const cart = useCartStore()

const allChecked = computed({
  get: () => cart.items.length > 0 && cart.items.every((item) => item.checked),
  set: (val: boolean) => cart.toggleCheckAll(val)
})

function goCheckout() {
  if (cart.checkedItems.length === 0) {
    ElMessage.warning('请选择要购买的商品')
    return
  }
  router.push('/checkout')
}

function removeItem(productId: number) {
  ElMessageBox.confirm('确定要移除该商品吗？', '提示', { type: 'warning' })
    .then(() => cart.removeFromCart(productId))
    .catch(() => {})
}
</script>

<template>
  <div class="cart-page">
    <h2>购物车</h2>
    <div v-if="cart.items.length === 0" class="empty">
      <el-empty description="购物车是空的">
        <el-button type="primary" @click="router.push('/')">去逛逛</el-button>
      </el-empty>
    </div>
    <template v-else>
      <div class="cart-list">
        <div class="cart-header">
          <el-checkbox v-model="allChecked" />
          <span>商品</span>
          <span>单价</span>
          <span>数量</span>
          <span>小计</span>
          <span>操作</span>
        </div>
        <div v-for="item in cart.items" :key="item.productId" class="cart-item">
          <el-checkbox v-model="item.checked" @change="cart.toggleCheck(item.productId)" />
          <div class="product-info">
            <img :src="item.image || 'https://placehold.co/80x80/eee/999?text=No+Image'" width="60" />
            <span>{{ item.productName }}</span>
          </div>
          <span class="price">¥{{ item.price.toFixed(2) }}</span>
          <el-input-number
            :model-value="item.quantity"
            :min="1"
            size="small"
            @update:model-value="(v: number) => cart.updateQuantity(item.productId, v || 1)"
          />
          <span class="subtotal">¥{{ (item.price * item.quantity).toFixed(2) }}</span>
          <el-button type="danger" text @click="removeItem(item.productId)">删除</el-button>
        </div>
      </div>
      <div class="cart-footer">
        <el-checkbox v-model="allChecked" />
        <span class="total">合计: ¥{{ cart.checkedTotal.toFixed(2) }}</span>
        <el-button type="primary" size="large" @click="goCheckout">去结算 ({{ cart.checkedItems.length }})</el-button>
      </div>
    </template>
  </div>
</template>

<style scoped>
.cart-page { max-width: 1000px; margin: 0 auto; padding: 20px; }
.cart-page h2 { margin-bottom: 20px; }
.empty { padding: 60px 0; }
.cart-header, .cart-item, .cart-footer {
  display: grid;
  grid-template-columns: 40px 2fr 1fr 130px 1fr 80px;
  align-items: center;
  gap: 10px;
  padding: 12px 0;
}
.cart-header { border-bottom: 2px solid #eee; font-weight: 600; color: #666; }
.cart-item { border-bottom: 1px solid #f0f0f0; }
.product-info { display: flex; align-items: center; gap: 10px; }
.product-info img { border-radius: 4px; }
.price, .subtotal { color: #e74c3c; font-weight: 600; }
.cart-footer {
  margin-top: 20px;
  padding: 16px;
  background: #fafafa;
  border-radius: 8px;
}
.total { font-size: 18px; font-weight: 700; color: #e74c3c; margin: 0 16px 0 8px; }
</style>
