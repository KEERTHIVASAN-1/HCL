import api from './api'

export const authService = {
  async login(email, password) {
    const { data } = await api.post('/auth/login', { email, password })
    sessionStorage.setItem('hostelhub-access-token', data.token)
    return data
  },
  async getCurrentUser() {
    const { data } = await api.get('/auth/me')
    return data
  },
  async logout() {
    try {
      await api.post('/auth/logout')
    } finally {
      sessionStorage.removeItem('hostelhub-access-token')
    }
  },
}
