import axios, { AxiosError } from 'axios'

const api = axios.create({
  baseURL: '/',
  withCredentials: true,
  headers: { 'Content-Type': 'application/json' },
})

let isRefreshing = false
let refreshQueue: Array<(token: boolean) => void> = []

api.interceptors.response.use(
  (response) => response,
  async (error: AxiosError) => {
    const originalRequest = error.config as typeof error.config & { _retry?: boolean }

    if (error.response?.status === 401 && !originalRequest?._retry) {
      if (isRefreshing) {
        return new Promise((resolve, reject) => {
          refreshQueue.push((success) => {
            if (success) resolve(api(originalRequest!))
            else reject(error)
          })
        })
      }

      originalRequest!._retry = true
      isRefreshing = true

      try {
        await api.post('/api/v1/auth/refresh')
        refreshQueue.forEach((cb) => cb(true))
        refreshQueue = []
        return api(originalRequest!)
      } catch {
        refreshQueue.forEach((cb) => cb(false))
        refreshQueue = []
        window.location.href = '/'
        return Promise.reject(error)
      } finally {
        isRefreshing = false
      }
    }

    return Promise.reject(error)
  }
)

export default api
