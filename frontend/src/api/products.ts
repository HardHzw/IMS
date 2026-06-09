import { createCrudApi } from './crudFactory'

export interface Product {
  id?: number
  productCode: string
  name: string
  categoryId: number
  categoryName?: string
  brandId: number
  brandName?: string
  unit: string
  specs?: string
  description?: string
  minStock: number
  maxStock: number
  createdAt?: string
  updatedAt?: string
}

export interface Category {
  id?: number
  name: string
  sortOrder: number
}

export interface Brand {
  id?: number
  name: string
  description?: string
}

export const productApi = createCrudApi('/products')
export const categoryApi = createCrudApi('/products/categories')
export const brandApi = createCrudApi('/products/brands')
