let unauthorizedHandler = null

export function registerUnauthorizedHandler(handler) {
  unauthorizedHandler = typeof handler === 'function' ? handler : null
}

export function notifyUnauthorized() {
  if (unauthorizedHandler) {
    unauthorizedHandler()
  }
}
