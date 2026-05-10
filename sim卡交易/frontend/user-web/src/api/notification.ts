import request from './request'
import type { ApiResponse, NotificationItem } from '@/types'

export function getNotifications(params: { page?: number; size?: number }) {
  return request.get<ApiResponse<{ total: number; page: number; size: number; items: NotificationItem[] }>>('/notifications', { params })
}

export function getUnreadCount() {
  return request.get<ApiResponse<{ count: number }>>('/notifications/unread-count')
}

export function markAsRead(ids: number[]) {
  return request.post<ApiResponse<null>>('/notifications/read', { ids })
}
