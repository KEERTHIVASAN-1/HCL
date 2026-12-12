import api from './api'

export const studentService = {
  async getAll() {
    const { data } = await api.get('/students')
    return data
  },
  async getById(id) {
    const { data } = await api.get(`/students/${id}`)
    return data
  },
  async create(payload) {
    const { data } = await api.post('/students', payload)
    return data
  },
  async update(id, payload) {
    const { data } = await api.put(`/students/${id}`, payload)
    return data
  },
  async remove(id) {
    await api.delete(`/students/${id}`)
    return true
  },
  async assignRoom(studentId, roomId) {
    const { data } = await api.put(`/students/${studentId}/room/${roomId}`)
    return data
  },
  async vacateRoom(studentId) {
    await api.delete(`/students/${studentId}/room`)
  },
}
