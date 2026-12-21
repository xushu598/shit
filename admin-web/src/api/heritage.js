import request from '@/utils/request'

// ---------- 非遗项目 ----------
export function pageProject(params) {
  return request.get('/admin/heritage/project/page', { params })
}

export function getProject(id) {
  return request.get(`/admin/heritage/project/${id}`)
}

export function saveProject(data) {
  return request.post('/admin/heritage/project', data)
}

export function deleteProject(id) {
  return request.delete(`/admin/heritage/project/${id}`)
}

// ---------- 分类 ----------
export function categoryTree() {
  return request.get('/admin/heritage/category/tree')
}

export function saveCategory(data) {
  return request.post('/admin/heritage/category', data)
}

export function deleteCategory(id) {
  return request.delete(`/admin/heritage/category/${id}`)
}

// ---------- 地域 ----------
export function regionTree() {
  return request.get('/admin/heritage/region/tree')
}

export function saveRegion(data) {
  return request.post('/admin/heritage/region', data)
}

export function deleteRegion(id) {
  return request.delete(`/admin/heritage/region/${id}`)
}

// ---------- 传承人 ----------
export function pageInheritor(params) {
  return request.get('/admin/inheritor/page', { params })
}

export function saveInheritor(data) {
  return request.post('/admin/inheritor', data)
}

export function deleteInheritor(id) {
  return request.delete(`/admin/inheritor/${id}`)
}
