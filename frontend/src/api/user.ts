import request from './request'

export const userApi = {
  list(params: Record<string, unknown>) {
    return request.get('/users', { params })
  },
  create(data: Record<string, unknown>) {
    return request.post('/users', data)
  },
  update(id: number, data: Record<string, unknown>) {
    return request.put(`/users/${id}`, data)
  },
  resetPassword(id: number, password: string) {
    return request.put(`/users/${id}/reset-password`, { password })
  },
  toggleStatus(id: number) {
    return request.put(`/users/${id}/toggle-status`)
  }
}
