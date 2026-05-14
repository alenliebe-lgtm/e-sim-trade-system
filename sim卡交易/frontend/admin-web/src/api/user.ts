import request from './request'

export interface AdminUser {
  id: number
  phone: string
  realName: string | null
  kycStatus: string
  role: string
  status: string
  avatarUrl: string | null
  lastLoginAt: string | null
  createdAt: string
}

export interface PageResult<T> {
  total: number
  page: number
  size: number
  items: T[]
}

export function getUsers(params: {
  keyword?: string
  kycStatus?: string
  page?: number
  size?: number
}) {
  return request.get('/admin/users', { params })
}

export function updateUserStatus(userId: number, status: string) {
  return request.put(`/admin/users/${userId}/status`, { status })
}

export function reviewKyc(userId: number, decision: string) {
  return request.post(`/admin/users/${userId}/kyc-review`, { decision })
}
