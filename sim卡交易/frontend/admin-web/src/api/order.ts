import request from './request'

export interface AdminOrder {
  id: number
  orderNo: string
  totalAmount: number
  status: string
  paidAt: string | null
  shippedAt: string | null
  completedAt: string | null
  createdAt: string
}

export interface AdminOrderDetail extends AdminOrder {
  userId: number
  shippingName: string | null
  shippingPhone: string | null
  shippingAddress: string | null
  remark: string | null
  items: {
    id: number
    productId: number
    productName: string
    productPrice: number
    quantity: number
    subtotal: number
  }[]
}

export function getOrders(params: {
  status?: string
  userId?: number
  page?: number
  size?: number
}) {
  return request.get('/admin/orders', { params })
}

export function getOrderDetail(orderNo: string) {
  return request.get(`/admin/orders/${orderNo}`)
}

export function shipOrder(orderNo: string, data: {
  shippingName?: string
  shippingPhone?: string
  shippingAddress?: string
}) {
  return request.post(`/admin/orders/${orderNo}/ship`, data)
}

export function completeOrder(orderNo: string) {
  return request.post(`/admin/orders/${orderNo}/complete`)
}
