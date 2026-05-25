import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: '/api/v1',
  timeout: 15000,
  withCredentials: true
})

let isRefreshing = false
let refreshPromise: Promise<void> | null = null

request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code !== 200) {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return response
  },
  async (error) => {
    if (axios.isCancel(error) || error.code === 'ERR_CANCELED') {
      return Promise.reject(error)
    }

    if (error.response?.status === 401) {
      if (isRefreshing && refreshPromise) {
        try {
          await refreshPromise
          return request(error.config)
        } catch {
          window.location.href = '/login'
          return Promise.reject(error)
        }
      }

      isRefreshing = true
      refreshPromise = (async () => {
        try {
          await axios.post('/api/v1/auth/refresh', {}, { withCredentials: true })
        } catch {
          throw new Error('Refresh failed')
        }
      })()

      try {
        await refreshPromise
        isRefreshing = false
        refreshPromise = null
        return request(error.config)
      } catch {
        isRefreshing = false
        refreshPromise = null
        window.location.href = '/login'
        return Promise.reject(error)
      }
    }

    ElMessage.error(error.response?.data?.message || error.message || '网络错误')
    return Promise.reject(error)
  }
)

export default request
