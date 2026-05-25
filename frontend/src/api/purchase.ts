import request from './request'

export const purchaseOrderApi = {
  list(params: Record<string, unknown>) {
    return request.get('/purchase-orders', { params })
  },
  getById(id: number) {
    return request.get(`/purchase-orders/${id}`)
  },
  create(data: Record<string, unknown>) {
    return request.post('/purchase-orders', data)
  },
  update(id: number, data: Record<string, unknown>) {
    return request.put(`/purchase-orders/${id}`, data)
  },
  updateItems(id: number, items: Record<string, unknown>[]) {
    return request.put(`/purchase-orders/${id}/items`, items)
  },
  changeStatus(id: number, status: string) {
    return request.put(`/purchase-orders/${id}/status`, { status })
  },
  receive(id: number) {
    return request.put(`/purchase-orders/${id}/receive`)
  }
}
