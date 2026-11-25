import request from '../utils/request'

export function getAnnouncementList(params) {
  return request.get('/api/announcement/list', { params })
}

export function getAnnouncementById(id) {
  return request.get(`/api/announcement/${id}`)
}

export function addAnnouncement(data) {
  return request.post('/api/announcement/add', data)
}

export function updateAnnouncement(data) {
  return request.put('/api/announcement/update', data)
}

export function deleteAnnouncement(id) {
  return request.delete(`/api/announcement/${id}`)
}
