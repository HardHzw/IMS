import request from './request'

export const checkApi = {
  list(params: Record<string, unknown>) {
    return request.get('/inventory-checks', { params })
  },
  getById(id: number) {
    return request.get(`/inventory-checks/${id}`)
  },
  create(data: Record<string, unknown>) {
    return request.post('/inventory-checks', data)
  },
  submitItem(checkId: number, itemId: number, data: Record<string, unknown>) {
    return request.put(`/inventory-checks/${checkId}/items/${itemId}`, data)
  },
  complete(id: number) {
    return request.put(`/inventory-checks/${id}/complete`)
  }
}
