export function resolveErrorMessage(error, fallback = '操作失败，请稍后重试') {
  const serverMessage = error?.response?.data?.message
  if (typeof serverMessage === 'string' && serverMessage.trim()) {
    return serverMessage
  }

  if (error?.isAxiosError) {
    if (error.code === 'ECONNABORTED') {
      return '请求超时，请稍后重试'
    }
    if (!error.response) {
      return '无法连接服务器，请确认后端服务已启动'
    }
  }

  if (error?.message) {
    return error.message
  }
  return fallback
}
