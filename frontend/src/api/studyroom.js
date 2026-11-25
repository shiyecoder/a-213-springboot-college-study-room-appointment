import request from '../utils/request'

export function getStudyRoomList(params) {
  return request.get('/api/studyroom/list', { params })
}

export function getAllStudyRooms() {
  return request.get('/api/studyroom/all')
}

export function getStudyRoomById(id) {
  return request.get(`/api/studyroom/${id}`)
}

export function addStudyRoom(data) {
  return request.post('/api/studyroom/add', data)
}

export function updateStudyRoom(data) {
  return request.put('/api/studyroom/update', data)
}

export function deleteStudyRoom(id) {
  return request.delete(`/api/studyroom/${id}`)
}

export function updateStudyRoomStatus(id) {
  return request.put(`/api/studyroom/status/${id}`)
}
