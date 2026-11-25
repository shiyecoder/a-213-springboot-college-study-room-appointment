import request from '../utils/request'

export function getMessageList(params) {
  return request.get('/api/message/list', { params })
}

export function getMessageById(id) {
  return request.get(`/api/message/${id}`)
}

export function addMessage(data) {
  return request.post('/api/message/add', data)
}

export function deleteMessage(id) {
  return request.delete(`/api/message/${id}`)
}

export function replyMessage(id, data) {
  return request.put(`/api/message/reply/${id}`, data)
}
