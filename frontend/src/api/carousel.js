import request from '../utils/request'

export function getCarouselList(params) {
  return request.get('/api/carousel/list', { params })
}

export function getEnabledCarousels() {
  return request.get('/api/carousel/enabled')
}

export function getCarouselById(id) {
  return request.get(`/api/carousel/${id}`)
}

export function addCarousel(data) {
  return request.post('/api/carousel/add', data)
}

export function updateCarousel(data) {
  return request.put('/api/carousel/update', data)
}

export function deleteCarousel(id) {
  return request.delete(`/api/carousel/${id}`)
}
