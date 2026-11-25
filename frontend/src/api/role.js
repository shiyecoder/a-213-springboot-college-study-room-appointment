import request from '../utils/request'

export function getRoleList(params) {
  return request.get('/api/role/list', { params })
}

export function getAllRoles() {
  return request.get('/api/role/all')
}

export function addRole(data) {
  return request.post('/api/role/add', data)
}

export function updateRole(data) {
  return request.put('/api/role/update', data)
}

export function deleteRole(id) {
  return request.delete(`/api/role/${id}`)
}

export function assignMenus(roleId, menuIds) {
  return request.post('/api/role/assignMenus', { roleId, menuIds })
}

export function getRoleMenus(roleId) {
  return request.get(`/api/role/menus/${roleId}`)
}
