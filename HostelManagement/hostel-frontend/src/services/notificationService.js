import api, { USE_MOCK, mockDelay } from './api'
import { getState, setState } from '../data/store'

export const notificationService = {
  async getAll() {
    if (USE_MOCK) {
      await mockDelay(120)
      return getState().notifications
    }
    const { data } = await api.get('/notifications')
    return data
  },
  async markRead(id) {
    if (USE_MOCK) {
      setState((state) => ({
        ...state,
        notifications: state.notifications.map((item) =>
          item.id === id ? { ...item, read: true } : item,
        ),
      }))
      return true
    }
    await api.post(`/notifications/${id}/read`)
    return true
  },
  async markAllRead() {
    if (USE_MOCK) {
      setState((state) => ({
        ...state,
        notifications: state.notifications.map((item) => ({ ...item, read: true })),
      }))
      return true
    }
    await api.post('/notifications/read-all')
    return true
  },
}
