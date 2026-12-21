import request from '@/utils/request'

/** 获取看板统计数据 */
export function getDashboard() {
  return request.get('/admin/stats/dashboard')
}
