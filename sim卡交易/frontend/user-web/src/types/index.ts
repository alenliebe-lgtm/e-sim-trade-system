export interface ApiResponse<T> {
  code: number
  message: string
  data: T
  timestamp: number
}

export interface PageResult<T> {
  total: number
  page: number
  size: number
  items: T[]
}

export interface UserProfile {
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

export interface LoginResponse {
  accessToken: string
  refreshToken: string
  tokenType: string
  expiresIn: number
  user: UserProfile
}

export interface ProductItem {
  id: number
  name: string
  description: string
  categoryId: number
  operator: string
  price: number
  faceValue: number
  dataPlan: string | null
  voicePlan: string | null
  smsPlan: string | null
  validityDays: number
  activationMode: string | null
  imageUrls: string[]
  tags: string[]
  status: string
  availableStock: number
  createdAt: string
}

export interface CategoryItem {
  id: number
  name: string
  sortOrder: number
  icon: string | null
  children: CategoryItem[] | null
}

export const OperatorLabels: Record<string, string> = {
  CHINA_MOBILE: '中国移动',
  CHINA_UNICOM: '中国联通',
  CHINA_TELECOM: '中国电信',
  BROADCAST: '广电'
}

export const OperatorColors: Record<string, string> = {
  CHINA_MOBILE: '#1890ff',
  CHINA_UNICOM: '#e74c3c',
  CHINA_TELECOM: '#2ecc71',
  BROADCAST: '#9b59b6'
}
