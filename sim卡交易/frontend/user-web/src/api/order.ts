import request from './request'
import type { ApiResponse, PageResult, OrderResponse, OrderDetailResponse } from '@/types'

export function createOrder(data: {
  items: { productId: number; quantity: number }[]
  shippingName?: string
  shippingPhone?: string
  shippingAddress?: string
  remark?: string
}) {
  return request.post<ApiResponse<OrderDetailResponse>>('/orders', data)
}

export function getOrders(params: { page?: number; size?: number }) {
  return request.get<ApiResponse<PageResult<OrderResponse>>>('/orders', { params })
}

export function getOrderDetail(orderNo: string) {
  return request.get<ApiResponse<OrderDetailResponse>>(`/orders/${orderNo}`)
}

export function cancelOrder(orderNo: string) {
  return request.post<ApiResponse<null>>(`/orders/${orderNo}/cancel`)
}
