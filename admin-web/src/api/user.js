import request from '@/utils/request'

// 用户管理
export function pageUser(params) {
  return request.get('/admin/user/page', { params })
}

export function updateUserStatus(id, status) {
  return request.put('/admin/user/status', { id, status })
}

export function updateUserRole(id, role) {
  return request.put('/admin/user/role', { id, role })
}
