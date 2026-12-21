import request from '@/utils/request'

/** 获取图谱数据 */
export function getGraph() {
  return request.get('/graph')
}
