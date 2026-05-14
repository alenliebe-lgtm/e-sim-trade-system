<script setup lang="ts">
import { ref, onMounted, reactive } from 'vue'
import { getProducts, createProduct, updateProduct, deleteProduct, updateProductStatus, updateInventory, type AdminProduct } from '@/api/product'
import { ElMessage, ElMessageBox } from 'element-plus'

const products = ref<AdminProduct[]>([])
const total = ref(0)
const page = ref(1)
const loading = ref(false)

const dialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref(0)
const form = reactive({
  name: '', description: '', categoryId: 1, operator: 'CHINA_MOBILE',
  price: 0, faceValue: 0, dataPlan: '', voicePlan: '', smsPlan: '',
  validityDays: 30, stock: 100
})

onMounted(() => fetchProducts())

async function fetchProducts() {
  loading.value = true
  try {
    const res = await getProducts({ page: page.value, size: 10 })
    products.value = res.data.data.items
    total.value = res.data.data.total
  } finally { loading.value = false }
}

function openCreate() {
  isEdit.value = false
  editId.value = 0
  Object.assign(form, { name: '', description: '', categoryId: 1, operator: 'CHINA_MOBILE', price: 0, faceValue: 0, dataPlan: '', voicePlan: '', smsPlan: '', validityDays: 30, stock: 100 })
  dialogVisible.value = true
}

function openEdit(product: AdminProduct) {
  isEdit.value = true
  editId.value = product.id
  Object.assign(form, product)
  dialogVisible.value = true
}

async function handleSubmit() {
  try {
    if (isEdit.value) {
      await updateProduct(editId.value, form)
      ElMessage.success('更新成功')
    } else {
      await createProduct(form)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    fetchProducts()
  } catch {}
}

function handleDelete(id: number) {
  ElMessageBox.confirm('确定要删除该商品吗？', '提示', { type: 'warning' })
    .then(async () => {
      await deleteProduct(id)
      ElMessage.success('已删除')
      fetchProducts()
    }).catch(() => {})
}

function toggleStatus(product: AdminProduct) {
  const newStatus = product.status === 'ON_SALE' ? 'OFF_SALE' : 'ON_SALE'
  ElMessageBox.confirm(`确定要${newStatus === 'ON_SALE' ? '上架' : '下架'}该商品吗？`, '提示')
    .then(async () => {
      await updateProductStatus(product.id, newStatus)
      ElMessage.success('状态已更新')
      fetchProducts()
    }).catch(() => {})
}

const operatorMap: Record<string, string> = { CHINA_MOBILE: '中国移动', CHINA_UNICOM: '中国联通', CHINA_TELECOM: '中国电信', BROADCAST: '广电' }
</script>

<template>
  <div class="products-page">
    <h2>商品管理</h2>
    <div class="toolbar">
      <el-button type="primary" @click="openCreate">新增商品</el-button>
    </div>
    <el-table v-loading="loading" :data="products" border stripe>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="name" label="名称" min-width="180" />
      <el-table-column label="运营商" width="100">
        <template #default="{ row }">{{ operatorMap[row.operator] || row.operator }}</template>
      </el-table-column>
      <el-table-column prop="price" label="售价" width="80">
        <template #default="{ row }">¥{{ row.price.toFixed(2) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === 'ON_SALE' ? 'success' : 'info'" size="small">
            {{ row.status === 'ON_SALE' ? '上架' : '下架' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="availableStock" label="库存" width="80" />
      <el-table-column prop="createdAt" label="创建时间" width="170">
        <template #default="{ row }">{{ new Date(row.createdAt).toLocaleString('zh-CN') }}</template>
      </el-table-column>
      <el-table-column label="操作" width="280" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="openEdit(row)">编辑</el-button>
          <el-button size="small" :type="row.status === 'ON_SALE' ? 'warning' : 'success'" @click="toggleStatus(row)">
            {{ row.status === 'ON_SALE' ? '下架' : '上架' }}
          </el-button>
          <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination v-if="total > 10" v-model:current-page="page" :total="total" :page-size="10"
      layout="prev, pager, next" @current-change="fetchProducts"
      style="justify-content: center; margin-top: 20px" />

    <!-- Dialog -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑商品' : '新增商品'" width="560px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" /></el-form-item>
        <el-form-item label="运营商">
          <el-select v-model="form.operator">
            <el-option v-for="(label, val) in operatorMap" :key="val" :label="label" :value="val" />
          </el-select>
        </el-form-item>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="售价"><el-input-number v-model="form.price" :min="0" :precision="2" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="面值"><el-input-number v-model="form.faceValue" :min="0" :precision="2" /></el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="库存"><el-input-number v-model="form.stock" :min="0" /></el-form-item>
        <el-form-item label="流量"><el-input v-model="form.dataPlan" /></el-form-item>
        <el-form-item label="有效期(天)"><el-input-number v-model="form.validityDays" :min="1" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.products-page h2 { margin-bottom: 16px; }
.toolbar { margin-bottom: 16px; }
</style>
