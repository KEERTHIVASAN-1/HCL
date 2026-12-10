import api, { USE_MOCK, mockDelay } from './api'
import { getState, setState } from '../data/store'

export const roomService = {
  async getAll() {
    if (USE_MOCK) {
      await mockDelay()
      return getState().rooms
    }
    const { data } = await api.get('/rooms')
    return data
  },
  async getById(id) {
    if (USE_MOCK) {
      await mockDelay()
      return getState().rooms.find((item) => item.id === id) || null
    }
    const { data } = await api.get(`/rooms/${id}`)
    return data
  },
  async create(payload) {
    if (USE_MOCK) {
      await mockDelay()
      const room = {
        ...payload,
        id: payload.roomNumber,
        occupied: Number(payload.occupied || 0),
        capacity: Number(payload.capacity),
        monthlyFee: Number(payload.monthlyFee),
        floor: Number(payload.floor),
        amenities: payload.amenities || ['Wi-Fi'],
        status: payload.status || 'Available',
      }
      setState((state) => ({ ...state, rooms: [room, ...state.rooms] }))
      return room
    }
    const { data } = await api.post('/rooms', payload)
    return data
  },
  async update(id, payload) {
    if (USE_MOCK) {
      await mockDelay()
      let updated = null
      setState((state) => ({
        ...state,
        rooms: state.rooms.map((item) => {
          if (item.id !== id) return item
          updated = {
            ...item,
            ...payload,
            occupied: Number(payload.occupied ?? item.occupied),
            capacity: Number(payload.capacity ?? item.capacity),
            monthlyFee: Number(payload.monthlyFee ?? item.monthlyFee),
          }
          const available = updated.capacity - updated.occupied
          if (updated.status !== 'Maintenance') {
            updated.status = available <= 0 ? 'Occupied' : 'Available'
          }
          return updated
        }),
      }))
      return updated
    }
    const { data } = await api.put(`/rooms/${id}`, payload)
    return data
  },
}
