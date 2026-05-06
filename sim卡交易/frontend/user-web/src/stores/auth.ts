import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { UserProfile, LoginResponse } from '@/types'
import { login as loginApi, register as registerApi, sendSms as sendSmsApi } from '@/api/auth'

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string>(localStorage.getItem('accessToken') || '')
  const refreshToken = ref<string>(localStorage.getItem('refreshToken') || '')
  const userInfo = ref<UserProfile | null>(null)

  const storedUser = localStorage.getItem('userInfo')
  if (storedUser) {
    try {
      userInfo.value = JSON.parse(storedUser)
    } catch {}
  }

  const isLoggedIn = computed(() => !!token.value)

  function saveLoginResp(resp: LoginResponse) {
    token.value = resp.accessToken
    refreshToken.value = resp.refreshToken
    userInfo.value = resp.user
    localStorage.setItem('accessToken', resp.accessToken)
    localStorage.setItem('refreshToken', resp.refreshToken)
    localStorage.setItem('userInfo', JSON.stringify(resp.user))
  }

  async function login(phone: string, password: string) {
    const res = await loginApi(phone, password)
    saveLoginResp(res.data.data)
  }

  async function register(phone: string, password: string, smsCode: string) {
    const res = await registerApi(phone, password, smsCode)
    saveLoginResp(res.data.data)
  }

  async function sendSms(phone: string) {
    await sendSmsApi(phone)
  }

  function logout() {
    token.value = ''
    refreshToken.value = ''
    userInfo.value = null
    localStorage.removeItem('accessToken')
    localStorage.removeItem('refreshToken')
    localStorage.removeItem('userInfo')
  }

  return { token, refreshToken, userInfo, isLoggedIn, login, register, sendSms, logout }
})
