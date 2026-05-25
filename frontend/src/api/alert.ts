import request from './request'

export const alertApi = {
  list(params: Record<string, unknown>) {
    return request.get('/alerts', { params })
  },
  acknowledge(id: number) {
    return request.put(`/alerts/${id}/acknowledge`)
  }
}
