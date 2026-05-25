import request from './request'

export interface StockOverview {
  totalProducts: number
  totalQuantity: number
  totalValue: number
  lowStockCount: number
}

export interface StockItem {
  id: number
  productId: number
  productName: string
  productCode: string
  warehouseId: number
  warehouseName: string
  zoneId?: number
  zoneName?: string
  quantity: number
  location?: string
}

export interface StockInItem {
  id?: number
  stockInId?: number
  productId: number
  productName?: string
  productCode?: string
  quantity: number
  unit?: string
  warehouseId?: number
  warehouseName?: string
  remark?: string
}

export interface StockIn {
  id?: number
  stockInNo?: string
  type?: string
  warehouseId: number
  warehouseName?: string
  items: StockInItem[]
  status?: string
  remark?: string
  createdAt?: string
}

export interface StockOutItem {
  id?: number
  stockOutId?: number
  productId: number
  productName?: string
  productCode?: string
  quantity: number
  unit?: string
  warehouseId?: number
  warehouseName?: string
  remark?: string
}

export interface StockOut {
  id?: number
  stockOutNo?: string
  type?: string
  warehouseId: number
  warehouseName?: string
  items: StockOutItem[]
  status?: string
  remark?: string
  createdAt?: string
}

export const stockApi = {
  overview(params: Record<string, unknown>) {
    return request.get('/stock/overview', { params })
  },
  byWarehouse(warehouseId: number, params?: Record<string, unknown>) {
    return request.get(`/stock/warehouse/${warehouseId}`, { params })
  }
}

export const stockInApi = {
  list(params: Record<string, unknown>) {
    return request.get('/stock-in', { params })
  },
  getById(id: number) {
    return request.get(`/stock-in/${id}`)
  },
  create(data: StockIn) {
    return request.post('/stock-in', data)
  },
  confirm(id: number) {
    return request.put(`/stock-in/${id}/confirm`)
  }
}

export const stockOutApi = {
  list(params: Record<string, unknown>) {
    return request.get('/stock-out', { params })
  },
  getById(id: number) {
    return request.get(`/stock-out/${id}`)
  },
  create(data: StockOut) {
    return request.post('/stock-out', data)
  },
  confirm(id: number) {
    return request.put(`/stock-out/${id}/confirm`)
  }
}
