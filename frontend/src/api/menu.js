import request from '../utils/request'

export function getMenuList() {
  return request.get('/api/menu/list')
}

export function getUserMenus() {
  return request.get('/api/menu/user')
}

export function addMenu(data) {
  return request.post('/api/menu/add', data)
}

export function updateMenu(data) {
  return request.put('/api/menu/update', data)
}

export function deleteMenu(id) {
  return request.delete(`/api/menu/${id}`)
}
