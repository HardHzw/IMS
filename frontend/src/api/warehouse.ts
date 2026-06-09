import { createCrudApi } from './crudFactory'

export interface Warehouse {
  id?: number
  code: string
  name: string
  address: string
  managerName?: string
  phone?: string
  status: 'ACTIVE' | 'DISABLED'
  createdAt?: string
  updatedAt?: string
}

export const warehouseApi = createCrudApi('/warehouses')
