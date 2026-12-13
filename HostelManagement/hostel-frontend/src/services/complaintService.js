import api from './api'

export const complaintService = {
  async getAll() {
    const { data } = await api.get('/complaints')
    return data
  },
  async getById(id) {
    const { data } = await api.get(`/complaints/${id}`)
    return data
  },
  async create(payload) {
    const { data } = await api.post('/complaints', payload)
    return data
  },
  async updateStatus(id, status) {
    const { data } = await api.patch(`/complaints/${id}/status`, { status })
    return data
  },
}
