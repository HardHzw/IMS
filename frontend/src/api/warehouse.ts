import request from './request'

export interface Warehouse {
  id?: number
  code: string
  name: string
  address: string
  managerName?: string
  phone?: string
  status: 'ENABLED' | 'DISABLED'
  createdAt?: string
  updatedAt?: string
}

export interface WarehouseZone {
  id?: number
  warehouseId: number
  name: string
  code: string
  description?: string
}

export const warehouseApi = {
  list(params: Record<string, unknown>) {
    return request.get('/warehouses', { params })
  },
  getById(id: number) {
    return request.get(`/warehouses/${id}`)
  },
  create(data: Warehouse) {
    return request.post('/warehouses', data)
  },
  update(id: number, data: Warehouse) {
    return request.put(`/warehouses/${id}`, data)
  },
  delete(id: number) {
    return request.delete(`/warehouses/${id}`)
  }
}

export const warehouseZoneApi = {
  getByWarehouseId(warehouseId: number) {
    return request.get(`/warehouses/${warehouseId}/zones`)
  },
  create(warehouseId: number, data: WarehouseZone) {
    return request.post(`/warehouses/${warehouseId}/zones`, data)
  },
  update(warehouseId: number, id: number, data: WarehouseZone) {
    return request.put(`/warehouses/${warehouseId}/zones/${id}`, data)
  },
  delete(warehouseId: number, id: number) {
    return request.delete(`/warehouses/${warehouseId}/zones/${id}`)
  }
}
