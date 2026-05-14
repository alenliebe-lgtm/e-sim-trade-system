<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getOrders, getOrderDetail, shipOrder, completeOrder, type AdminOrder, type AdminOrderDetail } from '@/api/order'
import { ElMessage, ElMessageBox } from 'element-plus'

const orders = ref<AdminOrder[]>([])
const total = ref(0)
const page = ref(1)
const loading = ref(false)
const statusFilter = ref('')

const detailVisible = ref(false)
const detail = ref<AdminOrderDetail | null>(null)
const detailLoading = ref(false)

const statusLabels: Record<string, string> = {
  PENDING_PAYMENT: '待支付', PAID: '已支付', PROCESSING: '处理中',
  SHIPPED: '已发货', COMPLETED: '已完成', CANCELLED: '已取消',
  REFUNDING: '退款中', REFUNDED: '已退款'
}

onMounted(() => fetchOrders())

async function fetchOrders() {
  loading.value = true
  try {
    const res = await getOrders({
      page: page.value, size: 10,
      status: statusFilter.value || undefined
    })
    orders.value = res.data.data.items
    total.value = res.data.data.total
  } finally { loading.value = false }
}

async function openDetail(orderNo: string) {
  detailVisible.value = true
  detailLoading.value = true
  try {
    const res = await getOrderDetail(orderNo)
    detail.value = res.data.data
  } finally { detailLoading.value = false }
}

function handleShip(orderNo: string) {
  ElMessageBox.confirm('确定标记该订单为已发货吗？', '提示', { type: 'warning' })
    .then(async () => {
      await shipOrder(orderNo, {})
      ElMessage.success('已发货')
      fetchOrders()
      if (detail.value) detail.value.status = 'SHIPPED'
    }).catch(() => {})
}

function handleComplete(orderNo: string) {
  ElMessageBox.confirm('确定标记该订单为已完成吗？', '提示', { type: 'warning' })
    .then(async () => {
      await completeOrder(orderNo)
      ElMessage.success('已完成')
      fetchOrders()
      if (detail.value) detail.value.status = 'COMPLETED'
    }).catch(() => {})
}
</script>

<template>
  <div class="orders-page">
    <h2>订单管理</h2>
    <div class="toolbar">
      <el-select v-model="statusFilter" placeholder="订单状态" clearable @change="page = 1; fetchOrders()" style="width: 160px">
        <el-option v-for="(label, val) in statusLabels" :key="val" :label="label" :value="val" />
      </el-select>
    </div>
    <el-table v-loading="loading" :data="orders" border stripe>
      <el-table-column prop="orderNo" label="订单号" width="200" />
      <el-table-column label="金额" width="100">
        <template #default="{ row }">¥{{ row.totalAmount.toFixed(2) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 'PENDING_PAYMENT' ? 'warning' : row.status === 'CANCELLED' ? 'info' : 'success'" size="small">
            {{ statusLabels[row.status] || row.status }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" width="170">
        <template #default="{ row }">{{ new Date(row.createdAt).toLocaleString('zh-CN') }}</template>
      </el-table-column>
      <el-table-column label="操作" width="280">
        <template #default="{ row }">
          <el-button size="small" @click="openDetail(row.orderNo)">详情</el-button>
          <el-button v-if="row.status === 'PAID' || row.status === 'PROCESSING'" size="small" type="primary" @click="handleShip(row.orderNo)">发货</el-button>
          <el-button v-if="row.status === 'SHIPPED'" size="small" type="success" @click="handleComplete(row.orderNo)">完成</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination v-if="total > 10" v-model:current-page="page" :total="total" :page-size="10"
      layout="prev, pager, next" @current-change="fetchOrders"
      style="justify-content: center; margin-top: 20px" />

    <!-- Detail Dialog -->
    <el-dialog v-model="detailVisible" title="订单详情" width="600px">
      <div v-if="detailLoading" v-loading="detailLoading" style="min-height: 200px" />
      <div v-else-if="detail">
        <div class="detail-row"><span>订单号</span><span>{{ detail.orderNo }}</span></div>
        <div class="detail-row"><span>用户ID</span><span>{{ detail.userId }}</span></div>
        <div class="detail-row"><span>总金额</span><span class="price">¥{{ detail.totalAmount.toFixed(2) }}</span></div>
        <div class="detail-row"><span>状态</span><el-tag size="small">{{ statusLabels[detail.status] || detail.status }}</el-tag></div>
        <div class="detail-row"><span>收货人</span><span>{{ detail.shippingName }}</span></div>
        <div class="detail-row"><span>手机号</span><span>{{ detail.shippingPhone }}</span></div>
        <div class="detail-row"><span>地址</span><span>{{ detail.shippingAddress }}</span></div>
        <div class="detail-row"><span>备注</span><span>{{ detail.remark || '-' }}</span></div>
        <h4 style="margin-top: 16px">商品明细</h4>
        <div v-for="item in detail.items" :key="item.id" class="item-row">
          <span>{{ item.productName }} x{{ item.quantity }}</span>
          <span>¥{{ item.subtotal.toFixed(2) }}</span>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<style scoped>
.orders-page h2 { margin-bottom: 16px; }
.toolbar { margin-bottom: 16px; }
.detail-row { display: flex; justify-content: space-between; align-items: center; padding: 10px 0; border-bottom: 1px solid #f5f5f5; }
.detail-row span:first-child { color: #999; }
.price { color: #e74c3c; font-weight: 700; }
.item-row { display: flex; justify-content: space-between; padding: 6px 0; }
</style>
