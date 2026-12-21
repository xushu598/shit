import request from '@/utils/request'

export function listHotels(params) {
  return request.get('/admin/hotels', { params })
}

export function saveHotel(data) {
  return data.id ? request.put('/admin/hotels', data) : request.post('/admin/hotels', data)
}

export function deleteHotel(id) {
  return request.delete(`/admin/hotels/${id}`)
}
