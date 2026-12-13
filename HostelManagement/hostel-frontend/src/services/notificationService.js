import api from './api'

export const notificationService = {
  async getAll() {
    const { data } = await api.get('/notifications')
    return data
  },
  async markRead(id) {
    const { data } = await api.put(`/notifications/${id}/read`)
    return data
  },
}
