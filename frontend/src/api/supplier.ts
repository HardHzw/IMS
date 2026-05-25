import request from './request'

export interface Supplier {
  id?: number
  code: string
  name: string
  contactPerson?: string
  phone?: string
  address?: string
  status: string
}

export const supplierApi = {
  list(params: Record<string, unknown>) {
    return request.get('/suppliers', { params })
  },
  getById(id: number) {
    return request.get(`/suppliers/${id}`)
  },
  create(data: Supplier) {
    return request.post('/suppliers', data)
  },
  update(id: number, data: Supplier) {
    return request.put(`/suppliers/${id}`, data)
  },
  delete(id: number) {
    return request.delete(`/suppliers/${id}`)
  }
}
