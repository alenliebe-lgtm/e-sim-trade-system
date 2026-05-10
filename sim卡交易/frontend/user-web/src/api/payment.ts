import request from './request'
import type { ApiResponse, PaymentResponse } from '@/types'

export function createPayment(data: {
  orderId: number
  orderNo: string
  amount: number
  method: string
}) {
  return request.post<ApiResponse<PaymentResponse>>('/payments', data)
}

export function getPayment(paymentNo: string) {
  return request.get<ApiResponse<PaymentResponse>>(`/payments/${paymentNo}`)
}
