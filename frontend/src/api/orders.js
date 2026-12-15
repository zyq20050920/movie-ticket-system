import http from './http'

export function fetchSeatMap(showtimeId) {
  return http.get(`/showtimes/${showtimeId}/seats`)
}

export function createOrder(payload) {
  return http.post('/orders', payload)
}

export function fetchMyOrders(params) {
  return http.get('/orders/my', { params })
}

export function fetchOrderDetail(id) {
  return http.get(`/orders/${id}`)
}

export function payOrder(id) {
  return http.post(`/orders/${id}/pay`)
}

export function cancelOrder(id) {
  return http.post(`/orders/${id}/cancel`)
}

export function refundOrder(id) {
  return http.post(`/orders/${id}/refund`)
}

export function fetchAdminOrders(params) {
  return http.get('/admin/orders', { params })
}
