import request from './request'

export const transferApi = {
  list(params: Record<string, unknown>) {
    return request.get('/transfers', { params })
  },
  getById(id: number) {
    return request.get(`/transfers/${id}`)
  },
  create(data: Record<string, unknown>) {
    return request.post('/transfers', data)
  },
  confirm(id: number) {
    return request.put(`/transfers/${id}/confirm`)
  }
}
