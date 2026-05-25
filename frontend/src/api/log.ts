import request from './request'

export const logApi = {
  list(params: Record<string, unknown>) {
    return request.get('/logs', { params })
  }
}
