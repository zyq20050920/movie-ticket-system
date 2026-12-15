import { defineStore } from 'pinia'
import { ref } from 'vue'

import { getHealth } from '@/api/health'

export const useHealthStore = defineStore('health', () => {
  const status = ref('idle')
  const code = ref(null)
  const message = ref('')
  const checkedAt = ref(null)

  async function check() {
    if (status.value === 'loading') {
      return
    }

    status.value = 'loading'

    try {
      const data = await getHealth()
      code.value = data?.code ?? null
      message.value = data?.message ?? ''
      status.value = data?.code === 0 ? 'online' : 'offline'
    } catch (error) {
      code.value = null
      message.value = error?.response ? `HTTP ${error.response.status}` : '无法连接后端服务'
      status.value = 'offline'
    } finally {
      checkedAt.value = new Date()
    }
  }

  return {
    status,
    code,
    message,
    checkedAt,
    check,
  }
})
