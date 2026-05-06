<script setup lang="ts">
import type { ProductItem } from '@/types'
import { OperatorLabels, OperatorColors } from '@/types'

defineProps<{
  product: ProductItem
}>()
</script>

<template>
  <div class="product-card" @click="$router.push(`/product/${product.id}`)">
    <div class="card-image">
      <el-image v-if="product.imageUrls && product.imageUrls.length > 0"
        :src="product.imageUrls[0]"
        fit="cover"
        style="width: 100%; height: 180px;" />
      <div v-else class="placeholder-img">
        <el-icon :size="40"><PictureFilled /></el-icon>
      </div>
      <span class="operator-tag" :style="{ background: OperatorColors[product.operator] }">
        {{ OperatorLabels[product.operator] }}
      </span>
    </div>
    <div class="card-body">
      <h3 class="card-title">{{ product.name }}</h3>
      <p class="card-desc" v-if="product.dataPlan">{{ product.dataPlan }}</p>
      <div class="card-footer">
        <span class="card-price">¥{{ product.price }}</span>
        <span class="card-stock" v-if="product.availableStock > 0">
          库存 {{ product.availableStock }}
        </span>
      </div>
    </div>
  </div>
</template>

<style scoped>
.product-card {
  background: white;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
  border: 1px solid #eee;
}
.product-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}
.card-image {
  position: relative;
  height: 180px;
  overflow: hidden;
}
.placeholder-img {
  width: 100%;
  height: 180px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f0f0;
  color: #ccc;
}
.operator-tag {
  position: absolute;
  top: 8px;
  right: 8px;
  color: white;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}
.card-body {
  padding: 12px;
}
.card-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.card-desc {
  font-size: 12px;
  color: #999;
  margin-bottom: 8px;
}
.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.card-price {
  font-size: 18px;
  font-weight: 700;
  color: #e74c3c;
}
.card-stock {
  font-size: 12px;
  color: #999;
}
</style>
