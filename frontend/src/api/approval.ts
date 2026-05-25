import request from './request'

export const approvalApi = {
  pending(params: Record<string, unknown>) {
    return request.get('/approvals/pending', { params })
  },
  processed(params: Record<string, unknown>) {
    return request.get('/approvals/processed', { params })
  },
  approve(id: number, comment?: string) {
    return request.put(`/approvals/${id}/approve`, { comment })
  },
  reject(id: number, comment: string) {
    return request.put(`/approvals/${id}/reject`, { comment })
  }
}
