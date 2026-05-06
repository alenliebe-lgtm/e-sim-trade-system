import request from './request'
import type { ApiResponse, LoginResponse, UserProfile } from '@/types'

export function sendSms(phone: string) {
  return request.post<ApiResponse<null>>('/auth/send-sms', { phone })
}

export function register(phone: string, password: string, smsCode: string) {
  return request.post<ApiResponse<LoginResponse>>('/auth/register', { phone, password, smsCode })
}

export function login(phone: string, password: string) {
  return request.post<ApiResponse<LoginResponse>>('/auth/login', { phone, password })
}

export function refreshToken(refreshToken: string) {
  return request.post<ApiResponse<LoginResponse>>('/auth/refresh', { refreshToken })
}

export function getProfile() {
  return request.get<ApiResponse<UserProfile>>('/users/me')
}

export function updateProfile(data: { realName?: string; avatarUrl?: string }) {
  return request.put<ApiResponse<UserProfile>>('/users/me', data)
}

export function submitKyc(data: { realName: string; idCardNumber: string }) {
  return request.post<ApiResponse<null>>('/users/kyc', data)
}
