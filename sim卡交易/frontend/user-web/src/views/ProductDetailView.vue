<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getProductDetail } from '@/api/product'
import type { ProductItem } from '@/types'
import { OperatorLabels, OperatorColors } from '@/types'
import { ElMessage } from 'element-plus'

const route = useRoute()
const product = ref<ProductItem | null>(null)
const loading = ref(true)

onMounted(async () => {
  try {
    const id = Number(route.params.id)
    const res = await getProductDetail(id)
    product.value = res.data.data
  } catch {
    ElMessage.error('商品不存在')
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div class="product-detail" v-loading="loading">
    <template v-if="product">
      <div class="detail-content">
        <div class="image-section">
          <el-image v-if="product.imageUrls && product.imageUrls.length > 0"
            :src="product.imageUrls[0]"
            fit="cover"
            style="width: 100%; height: 360px; border-radius: 8px;" />
          <div v-else class="no-image">
            <el-icon :size="64"><PictureFilled /></el-icon>
            <p>暂无图片</p>
          </div>
        </div>

        <div class="info-section">
          <h1 class="product-name">{{ product.name }}</h1>
          <el-tag :color="OperatorColors[product.operator]" effect="dark" style="color: white; border: none;">
            {{ OperatorLabels[product.operator] }}
          </el-tag>

          <div class="price-row">
            <span class="price">¥{{ product.price }}</span>
            <span class="face-value">面值 ¥{{ product.faceValue }}</span>
          </div>

          <el-descriptions :column="1" border style="margin-top: 20px;">
            <el-descriptions-item label="流量套餐">{{ product.dataPlan || '-' }}</el-descriptions-item>
            <el-descriptions-item label="语音套餐">{{ product.voicePlan || '-' }}</el-descriptions-item>
            <el-descriptions-item label="短信套餐">{{ product.smsPlan || '-' }}</el-descriptions-item>
            <el-descriptions-item label="有效期">{{ product.validityDays }}天</el-descriptions-item>
            <el-descriptions-item label="激活方式">{{ product.activationMode || '实名认证' }}</el-descriptions-item>
            <el-descriptions-item label="库存">{{ product.availableStock }} 件</el-descriptions-item>
          </el-descriptions>

          <p v-if="product.description" class="description">{{ product.description }}</p>

          <div class="action-row">
            <el-button type="primary" size="large" disabled>立即购买</el-button>
            <span class="phase-note">Phase 2 即将支持在线下单</span>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<style scoped>
.product-detail {
  padding: 20px 0;
}
.detail-content {
  display: flex;
  gap: 32px;
}
.image-section {
  flex: 1;
  min-width: 360px;
  max-width: 500px;
}
.no-image {
  width: 100%;
  height: 360px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #f0f0f0;
  border-radius: 8px;
  color: #999;
}
.info-section {
  flex: 1;
}
.product-name {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 12px;
  color: #333;
}
.price-row {
  margin: 16px 0;
}
.price {
  font-size: 32px;
  color: #e74c3c;
  font-weight: 700;
}
.face-value {
  margin-left: 12px;
  color: #999;
  text-decoration: line-through;
  font-size: 16px;
}
.description {
  margin-top: 16px;
  color: #666;
  font-size: 14px;
  line-height: 1.6;
}
.action-row {
  margin-top: 24px;
  display: flex;
  align-items: center;
  gap: 12px;
}
.phase-note {
  color: #999;
  font-size: 13px;
}

@media (max-width: 768px) {
  .detail-content {
    flex-direction: column;
  }
  .image-section {
    max-width: 100%;
    min-width: auto;
  }
}
</style>
