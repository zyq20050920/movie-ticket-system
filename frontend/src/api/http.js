import axios from 'axios'

import { clearAuthStorage, getToken } from '@/utils/authStorage'
import { notifyUnauthorized } from '@/utils/authBridge'

const http = axios.create({
  baseURL: '/api',
  timeout: 10000,
  headers: {
    Accept: 'application/json',
  },
})

http.interceptors.request.use((config) => {
  const token = getToken()
  if (token) {
    config.headers = config.headers ?? {}
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

http.interceptors.response.use(
  (response) => response.data,
  (error) => {
    if (error.response?.status === 401) {
      clearAuthStorage()
      notifyUnauthorized()
    }

    return Promise.reject(error)
  },
)

export default http
