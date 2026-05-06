import request from './request'
import type { ApiResponse, PageResult, ProductItem, CategoryItem } from '@/types'

export function getProducts(params: {
  categoryId?: number
  operator?: string
  keyword?: string
  page?: number
  size?: number
  sortBy?: string
  sortDir?: string
}) {
  return request.get<ApiResponse<PageResult<ProductItem>>>('/products', { params })
}

export function getProductDetail(id: number) {
  return request.get<ApiResponse<ProductItem>>(`/products/${id}`)
}

export function getCategories() {
  return request.get<ApiResponse<CategoryItem[]>>('/categories')
}
