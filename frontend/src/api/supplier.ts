import { createCrudApi } from './crudFactory'

export interface Supplier {
  id?: number
  code: string
  name: string
  contactPerson?: string
  phone?: string
  address?: string
  status: string
}

export const supplierApi = createCrudApi('/suppliers')
