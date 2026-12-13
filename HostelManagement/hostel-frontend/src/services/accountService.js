import api from './api'

export const accountService = {
  async getAll() {
    const { data } = await api.get('/auth/accounts')
    return data
  },
  async create(payload) {
    const { data } = await api.post('/auth/accounts', payload)
    return data
  },
  async changePassword(id, password) {
    await api.put(`/auth/accounts/${id}/password`, { password })
  },
}
