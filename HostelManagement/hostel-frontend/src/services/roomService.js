import api from './api'

export const roomService = {
  async getAll() {
    const { data } = await api.get('/rooms')
    return data
  },
  async getById(id) {
    const { data } = await api.get(`/rooms/${id}`)
    return data
  },
  async getAvailable() {
    const { data } = await api.get('/rooms/available')
    return data
  },
  async getStudents(id) {
    const { data } = await api.get(`/rooms/${id}/students`)
    return data
  },
  async create(payload) {
    const { data } = await api.post('/rooms', payload)
    return data
  },
  async update(id, payload) {
    const { data } = await api.put(`/rooms/${id}`, payload)
    return data
  },
  async remove(id) {
    await api.delete(`/rooms/${id}`)
  },
}
