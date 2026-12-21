import request from '@/utils/request'

// 题库管理
export function pageQuestion(params) {
  return request.get('/admin/quiz/page', { params })
}

export function saveQuestion(data) {
  return request.post('/admin/quiz', data)
}

export function deleteQuestion(id) {
  return request.delete(`/admin/quiz/${id}`)
}
