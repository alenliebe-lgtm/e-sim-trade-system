import request from './request'

export interface AdminProduct {
  id: number
  name: string
  description: string
  categoryId: number
  operator: string
  price: number
  faceValue: number
  status: string
  availableStock: number
  createdAt: string
}

export function getProducts(params: { page?: number; size?: number; keyword?: string }) {
  return request.get('/admin/products', { params })
}

export function createProduct(data: Record<string, unknown>) {
  return request.post('/admin/products', data)
}

export function updateProduct(id: number, data: Record<string, unknown>) {
  return request.put(`/admin/products/${id}`, data)
}

export function deleteProduct(id: number) {
  return request.delete(`/admin/products/${id}`)
}

export function updateProductStatus(id: number, status: string) {
  return request.put(`/admin/products/${id}/status`, { status })
}

export function updateInventory(id: number, data: { totalStock: number; availableStock: number }) {
  return request.put(`/admin/products/${id}/inventory`, data)
}
