import request from './request'
import { createCrudApi } from './crudFactory'

export const userApi = {
  ...createCrudApi('/users'),
  resetPassword(id: number, password: string) {
    return request.put(`/users/${id}/reset-password`, { password })
  },
  toggleStatus(id: number) {
    return request.put(`/users/${id}/toggle-status`)
  }
}
