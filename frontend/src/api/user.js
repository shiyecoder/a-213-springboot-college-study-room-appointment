import request from '../utils/request'

/* 获取用户列表（分页） */
export function getUserList(params) {
  return request.get('/api/user/list', { params })
}

/* 根据ID获取用户信息 */
export function getUserById(id) {
  return request.get(`/api/user/${id}`)
}

/* 新增用户 */
export function addUser(data) {
  return request.post('/api/user/add', data)
}

/* 更新用户信息 */
export function updateUser(data) {
  return request.put('/api/user/update', data)
}

/* 删除用户 */
export function deleteUser(id) {
  return request.delete(`/api/user/${id}`)
}

/* 切换用户状态 */
export function updateUserStatus(id) {
  return request.put(`/api/user/status/${id}`)
}

/* 审核用户 */
export function auditUser(id, status) {
  return request.put(`/api/user/audit/${id}`, { status })
}

/* 修改密码 */
export function updatePassword(data) {
  return request.put('/api/user/updatePassword', data)
}

/* 更新个人资料 */
export function updateProfile(data) {
  return request.put('/api/user/updateProfile', data)
}

/* 上传头像 */
export function uploadAvatar(data) {
  return request.post('/api/user/uploadAvatar', data, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}
