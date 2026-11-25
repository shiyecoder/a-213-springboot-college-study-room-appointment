import request from '../utils/request'

export function getComplaintList(params) {
  return request.get('/api/complaint/list', { params })
}

export function getComplaintById(id) {
  return request.get(`/api/complaint/${id}`)
}

export function addComplaint(data) {
  return request.post('/api/complaint/add', data)
}

export function deleteComplaint(id) {
  return request.delete(`/api/complaint/${id}`)
}

export function replyComplaint(id, data) {
  return request.put(`/api/complaint/reply/${id}`, data)
}

export function updateComplaintStatus(id, status) {
  return request.put(`/api/complaint/status/${id}`, { status })
}
