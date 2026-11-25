import request from '../utils/request'

export function getOverview() {
  return request.get('/api/statistics/overview')
}

export function getReservationTrend() {
  return request.get('/api/statistics/reservationTrend')
}

export function getRoomUsage() {
  return request.get('/api/statistics/roomUsage')
}

export function getReservationStatus() {
  return request.get('/api/statistics/reservationStatus')
}

export function getUserActivity() {
  return request.get('/api/statistics/userActivity')
}

export function getTimeSlotHeat() {
  return request.get('/api/statistics/timeSlotHeat')
}

export function getCheckInStats() {
  return request.get('/api/statistics/checkInStats')
}
