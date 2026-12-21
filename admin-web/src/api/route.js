import request from '@/utils/request'

export function listRoutes() {
  return request.get('/admin/routes/list')
}

export function getRoute(id) {
  return request.get(`/admin/routes/${id}`)
}

export function saveRoute(data) {
  return data.id ? request.put('/admin/routes', data) : request.post('/admin/routes', data)
}

export function deleteRoute(id) {
  return request.delete(`/admin/routes/${id}`)
}

export function listBadges() {
  return request.get('/admin/routes/badges')
}

export function saveBadge(data) {
  return data.id ? request.put('/admin/routes/badges', data) : request.post('/admin/routes/badges', data)
}

export function deleteBadge(id) {
  return request.delete(`/admin/routes/badges/${id}`)
}

export function listStops(routeId) {
  return request.get(`/admin/routes/${routeId}/stops`)
}

export function saveStop(data) {
  return data.id ? request.put('/admin/routes/stops', data) : request.post('/admin/routes/stops', data)
}

export function deleteStop(id) {
  return request.delete(`/admin/routes/stops/${id}`)
}

export function listTasks(routeId) {
  return request.get(`/admin/routes/${routeId}/tasks`)
}

export function saveTask(data) {
  return data.id ? request.put('/admin/routes/tasks', data) : request.post('/admin/routes/tasks', data)
}

export function deleteTask(id) {
  return request.delete(`/admin/routes/tasks/${id}`)
}

export function listSources(params) {
  return request.get('/admin/sources/list', params)
}

export function saveSource(data) {
  return data.id ? request.put('/admin/sources', data) : request.post('/admin/sources', data)
}

export function deleteSource(id) {
  return request.delete(`/admin/sources/${id}`)
}
