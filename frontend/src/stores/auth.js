import { computed, ref } from 'vue'
import { defineStore } from 'pinia'

import { getCurrentUser, login as loginRequest, register as registerRequest } from '@/api/auth'
import {
  clearAuthStorage,
  getStoredUser,
  getToken,
  setStoredUser,
  setToken,
} from '@/utils/authStorage'

function toUser(payload) {
  return {
    userId: payload.userId,
    username: payload.username,
    nickname: payload.nickname,
    role: payload.role,
    status: payload.status ?? null,
  }
}

export const useAuthStore = defineStore('auth', () => {
  const token = ref(getToken())
  const user = ref(getStoredUser())

  const isAuthenticated = computed(() => Boolean(token.value))
  const isAdmin = computed(() => user.value?.role === 'ADMIN')
  const roleLabel = computed(() => (isAdmin.value ? '管理员' : '普通用户'))

  function setSession(payload) {
    const nextUser = toUser(payload)
    token.value = payload.token
    user.value = nextUser
    setToken(payload.token)
    setStoredUser(nextUser)
  }

  function clearSession() {
    token.value = ''
    user.value = null
    clearAuthStorage()
  }

  async function login(credentials) {
    const response = await loginRequest(credentials)
    if (response?.code !== 0 || !response.data?.token) {
      throw new Error(response?.message || '登录失败')
    }
    setSession(response.data)
    return response.data
  }

  async function register(payload) {
    const response = await registerRequest(payload)
    if (response?.code !== 0) {
      throw new Error(response?.message || '注册失败')
    }
    return response.data
  }

  async function fetchCurrentUser() {
    if (!token.value) {
      return null
    }
    const response = await getCurrentUser()
    if (response?.code !== 0 || !response.data) {
      throw new Error(response?.message || '获取用户信息失败')
    }
    user.value = toUser(response.data)
    setStoredUser(user.value)
    return user.value
  }

  function logout() {
    clearSession()
  }

  return {
    token,
    user,
    isAuthenticated,
    isAdmin,
    roleLabel,
    setSession,
    clearSession,
    login,
    register,
    fetchCurrentUser,
    logout,
  }
})
