import request from '../utils/request'

export function getReservationList(params) {
  return request.get('/api/reservation/list', { params })
}

export function getMyReservations(params) {
  return request.get('/api/reservation/mine', { params })
}

export function addReservation(data) {
  return request.post('/api/reservation/add', data)
}

export function updateReservation(data) {
  return request.put('/api/reservation/update', data)
}

export function deleteReservation(id) {
  return request.delete(`/api/reservation/${id}`)
}

export function auditReservation(id, data) {
  return request.put(`/api/reservation/audit/${id}`, data)
}

export function cancelReservation(id) {
  return request.put(`/api/reservation/cancel/${id}`)
}
