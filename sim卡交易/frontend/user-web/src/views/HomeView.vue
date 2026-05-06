<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getProducts, getCategories } from '@/api/product'
import type { ProductItem, CategoryItem } from '@/types'
import ProductCard from '@/components/ProductCard.vue'

const products = ref<ProductItem[]>([])
const categories = ref<CategoryItem[]>([])
const total = ref(0)
const page = ref(1)
const size = 12
const loading = ref(false)
const keyword = ref('')
const selectedCategory = ref<number | undefined>()

onMounted(() => {
  fetchCategories()
  fetchProducts()
})

async function fetchCategories() {
  try {
    const res = await getCategories()
    categories.value = res.data.data || []
  } catch {}
}

async function fetchProducts() {
  loading.value = true
  try {
    const res = await getProducts({
      page: page.value,
      size,
      keyword: keyword.value || undefined,
      categoryId: selectedCategory.value
    })
    products.value = res.data.data.items || []
    total.value = res.data.data.total || 0
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  page.value = 1
  fetchProducts()
}

function handleCategoryClick(catId: number | undefined) {
  selectedCategory.value = catId
  page.value = 1
  fetchProducts()
}

function handlePageChange(newPage: number) {
  page.value = newPage
  fetchProducts()
}
</script>

<template>
  <div class="home">
    <div class="search-bar">
      <el-input v-model="keyword" placeholder="搜索SIM卡套餐..." size="large" clearable @clear="handleSearch" @keyup.enter="handleSearch">
        <template #append>
          <el-button @click="handleSearch">搜索</el-button>
        </template>
      </el-input>
    </div>

    <div class="category-tabs">
      <el-button :type="!selectedCategory ? 'primary' : 'default'" size="small" @click="handleCategoryClick(undefined)">
        全部
      </el-button>
      <template v-for="cat in categories" :key="cat.id">
        <el-button :type="selectedCategory === cat.id ? 'primary' : 'default'" size="small" @click="handleCategoryClick(cat.id)">
          {{ cat.name }}
        </el-button>
        <template v-if="cat.children">
          <el-button v-for="child in cat.children" :key="child.id"
            :type="selectedCategory === child.id ? 'primary' : 'default'"
            size="small"
            @click="handleCategoryClick(child.id)">
            {{ child.name }}
          </el-button>
        </template>
      </template>
    </div>

    <div v-loading="loading" class="product-grid">
      <ProductCard v-for="product in products" :key="product.id" :product="product" />
    </div>

    <div v-if="total > size" class="pagination">
      <el-pagination
        :current-page="page"
        :page-size="size"
        :total="total"
        layout="prev, pager, next"
        @current-change="handlePageChange"
      />
    </div>

    <el-empty v-if="!loading && products.length === 0" description="暂无商品" />
  </div>
</template>

<style scoped>
.home {
  padding: 0;
}
.search-bar {
  max-width: 600px;
  margin: 0 auto 20px;
}
.category-tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 24px;
  justify-content: center;
}
.product-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}
.pagination {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}

@media (max-width: 960px) {
  .product-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
@media (max-width: 600px) {
  .product-grid {
    grid-template-columns: 1fr;
  }
}
</style>
