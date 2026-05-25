import request from './request'

export const reportApi = {
  stockReport(warehouseId?: number) {
    return request.get('/reports/stock', { params: { warehouseId } })
  },
  inOutReport(params: Record<string, unknown>) {
    return request.get('/reports/in-out', { params })
  },
  turnoverReport(params: Record<string, unknown>) {
    return request.get('/reports/turnover', { params })
  }
}
