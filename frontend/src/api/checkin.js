import request from '../utils/request'

export function getCheckInList(params) {
  return request.get('/api/checkin/list', { params })
}

export function getCheckInById(id) {
  return request.get(`/api/checkin/${id}`)
}

export function checkIn(reservationId) {
  return request.post(`/api/checkin/checkin/${reservationId}`)
}

export function checkOut(reservationId) {
  return request.post(`/api/checkin/checkout/${reservationId}`)
}

export function updateCheckInStatus(id, status) {
  return request.put(`/api/checkin/status/${id}`, { status })
}
