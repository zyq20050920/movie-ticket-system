export function unwrapData(response, fallbackMessage = '请求失败') {
  if (!response || response.code !== 0) {
    throw new Error(response?.message || fallbackMessage)
  }
  return response.data
}
