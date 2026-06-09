import request from './request'
import { createCrudApi } from './crudFactory'

export const purchaseOrderApi = {
  ...createCrudApi('/purchase-orders'),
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
