import request from './request'
import { createCrudApi } from './crudFactory'

export const transferApi = {
  ...createCrudApi('/transfers'),
  confirm(id: number) {
    return request.put(`/transfers/${id}/confirm`)
  }
}
