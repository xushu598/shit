import request from '@/utils/request'

export function listFeedback(params) {
  return request.get('/admin/feedback', { params })
}
