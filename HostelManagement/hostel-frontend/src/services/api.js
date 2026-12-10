import axios from 'axios'

export const USE_MOCK = import.meta.env.VITE_USE_MOCK !== 'false'
export const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: { 'Content-Type': 'application/json' },
  timeout: 15000,
})

api.interceptors.request.use((config) => {
  const raw = localStorage.getItem('hostelhub-demo-session')
  if (raw) {
    try {
      const session = JSON.parse(raw)
      if (session?.token) {
        config.headers.Authorization = `Bearer ${session.token}`
      }
    } catch {
      /* ignore malformed demo session */
    }
  }
  return config
})

api.interceptors.response.use(
  (response) => response,
  (error) => {
    const message =
      error.response?.data?.message ||
      error.message ||
      'Unable to complete the request. Check the Spring Boot API.'
    return Promise.reject(new Error(message))
  },
)

export function mockDelay(ms = 280) {
  return new Promise((resolve) => setTimeout(resolve, ms))
}

export default api
