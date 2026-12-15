const TOKEN_KEY = 'movie_ticket_token'
const USER_KEY = 'movie_ticket_user'

export function getToken() {
  try {
    return window.localStorage.getItem(TOKEN_KEY) || ''
  } catch {
    return ''
  }
}

export function getStoredUser() {
  try {
    const raw = window.localStorage.getItem(USER_KEY)
    if (!raw) {
      return null
    }
    const user = JSON.parse(raw)
    return user && typeof user === 'object' ? user : null
  } catch {
    return null
  }
}

export function setToken(token) {
  try {
    window.localStorage.setItem(TOKEN_KEY, token)
  } catch {
    // 浏览器禁用本地存储时仍保留当前内存会话
  }
}

export function setStoredUser(user) {
  try {
    window.localStorage.setItem(USER_KEY, JSON.stringify(user))
  } catch {
    // 浏览器禁用本地存储时仍保留当前内存会话
  }
}

export function clearAuthStorage() {
  try {
    window.localStorage.removeItem(TOKEN_KEY)
    window.localStorage.removeItem(USER_KEY)
  } catch {
    // 清理失败时仍以内存状态为准
  }
}
