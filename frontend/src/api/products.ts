import request from './request'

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
  parentId: number | null
  sortOrder: number
  children?: Category[]
}

export interface Brand {
  id?: number
  name: string
  description?: string
}

export const productApi = {
  list(params: Record<string, unknown>) {
    return request.get('/products', { params })
  },
  getById(id: number) {
    return request.get(`/products/${id}`)
  },
  create(data: Product) {
    return request.post('/products', data)
  },
  update(id: number, data: Product) {
    return request.put(`/products/${id}`, data)
  },
  delete(id: number) {
    return request.delete(`/products/${id}`)
  }
}

export const categoryApi = {
  list() {
    return request.get('/products/categories')
  },
  tree() {
    return request.get('/products/categories/tree')
  },
  create(data: Category) {
    return request.post('/products/categories', data)
  },
  update(id: number, data: Category) {
    return request.put(`/products/categories/${id}`, data)
  },
  delete(id: number) {
    return request.delete(`/products/categories/${id}`)
  }
}

export const brandApi = {
  list(params: Record<string, unknown>) {
    return request.get('/products/brands', { params })
  },
  create(data: Brand) {
    return request.post('/products/brands', data)
  },
  update(id: number, data: Brand) {
    return request.put(`/products/brands/${id}`, data)
  },
  delete(id: number) {
    return request.delete(`/products/brands/${id}`)
  }
}
