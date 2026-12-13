import api from './api'

export const feeService = {
  async getAll() {
    const { data } = await api.get('/fees')
    return data
  },
  async getById(id) {
    const { data } = await api.get(`/fees/${id}`)
    return data
  },
  async recordPayment(id, payload) {
    const { data } = await api.post(`/fees/${id}/payments`, payload)
    return data
  },
  async create(payload) {
    const { data } = await api.post('/fees', payload)
    return data
  },
}
