import api from './api'

export const hostelBlockService = {
  async getAll() {
    const { data } = await api.get('/hostel-blocks')
    return data
  },
  async getById(id) {
    const { data } = await api.get(`/hostel-blocks/${id}`)
    return data
  },
  async create(payload) {
    const { data } = await api.post('/hostel-blocks', payload)
    return data
  },
  async update(id, payload) {
    const { data } = await api.put(`/hostel-blocks/${id}`, payload)
    return data
  },
  async remove(id) {
    await api.delete(`/hostel-blocks/${id}`)
  },
}
