import request from './request'

export function createCrudApi(basePath: string) {
  return {
    list(params?: Record<string, unknown>) {
      return request.get(basePath, { params })
    },
    getById(id: number) {
      return request.get(`${basePath}/${id}`)
    },
    create(data: Record<string, unknown>) {
      return request.post(basePath, data)
    },
    update(id: number, data: Record<string, unknown>) {
      return request.put(`${basePath}/${id}`, data)
    },
    delete(id: number) {
      return request.delete(`${basePath}/${id}`)
    },
  }
}
