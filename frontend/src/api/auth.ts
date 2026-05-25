import request from './request'

export interface LoginRequest {
  username: string
  password: string
}

export interface UserInfo {
  id: number
  username: string
  roles: string[]
}

export const authApi = {
  login(data: LoginRequest) {
    return request.post('/auth/login', data)
  },
  logout() {
    return request.post('/auth/logout')
  },
  refresh() {
    return request.post('/auth/refresh')
  },
  me() {
    return request.get('/auth/me')
  }
}
