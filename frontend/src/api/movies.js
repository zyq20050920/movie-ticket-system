import http from './http'

export function fetchMovies(params) {
  return http.get('/movies', { params })
}

export function fetchMovieGenres() {
  return http.get('/movies/genres')
}

export function fetchMovieDetail(id) {
  return http.get(`/movies/${id}`)
}
