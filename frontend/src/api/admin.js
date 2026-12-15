import http from './http'

export function fetchAdminMovies(params) {
  return http.get('/admin/movies', { params })
}

export function createMovie(payload) {
  return http.post('/admin/movies', payload)
}

export function updateMovie(id, payload) {
  return http.put(`/admin/movies/${id}`, payload)
}

export function updateMovieStatus(id, status) {
  return http.patch(`/admin/movies/${id}/status`, { status })
}

export function fetchAdminHalls(params) {
  return http.get('/admin/halls', { params })
}

export function createHall(payload) {
  return http.post('/admin/halls', payload)
}

export function updateHall(id, payload) {
  return http.put(`/admin/halls/${id}`, payload)
}

export function fetchAdminShowtimes(params) {
  return http.get('/admin/showtimes', { params })
}

export function createShowtime(payload) {
  return http.post('/admin/showtimes', payload)
}

export function updateShowtime(id, payload) {
  return http.put(`/admin/showtimes/${id}`, payload)
}

export function deleteShowtime(id) {
  return http.delete(`/admin/showtimes/${id}`)
}

export function fetchAdminUsers(params) {
  return http.get('/admin/users', { params })
}

export function updateUserStatus(id, status) {
  return http.patch(`/admin/users/${id}/status`, { status })
}

export function fetchAdminStats() {
  return http.get('/admin/stats')
}
