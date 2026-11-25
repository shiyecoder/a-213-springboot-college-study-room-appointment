import request from '../utils/request'

export function getSeatList(params) {
  return request.get('/api/seat/list', { params })
}

export function getSeatById(id) {
  return request.get(`/api/seat/${id}`)
}

export function addSeat(data) {
  return request.post('/api/seat/add', data)
}

export function updateSeat(data) {
  return request.put('/api/seat/update', data)
}

export function deleteSeat(id) {
  return request.delete(`/api/seat/${id}`)
}

export function getAvailableSeats(params) {
  return request.get('/api/seat/available', { params })
}
