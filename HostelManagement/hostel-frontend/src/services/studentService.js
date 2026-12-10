import api, { USE_MOCK, mockDelay } from './api'
import { getState, setState } from '../data/store'

const nextId = (items, prefix) => {
  const nums = items.map((item) => Number(String(item.id).replace(/\D/g, ''))).filter(Boolean)
  const max = nums.length ? Math.max(...nums) : 0
  return `${prefix}${String(max + 1).padStart(3, '0')}`
}

export const studentService = {
  async getAll() {
    if (USE_MOCK) {
      await mockDelay()
      return getState().students
    }
    const { data } = await api.get('/students')
    return data
  },
  async getById(id) {
    if (USE_MOCK) {
      await mockDelay()
      return getState().students.find((item) => item.id === id) || null
    }
    const { data } = await api.get(`/students/${id}`)
    return data
  },
  async create(payload) {
    if (USE_MOCK) {
      await mockDelay()
      const student = {
        ...payload,
        id: nextId(getState().students, 'STU'),
        roomId: payload.roomId || null,
        allocationStatus: payload.allocationStatus || 'Pending',
        accountStatus: payload.accountStatus || 'Active',
        joinedOn: new Date().toISOString().slice(0, 10),
      }
      setState((state) => ({ ...state, students: [student, ...state.students] }))
      return student
    }
    const { data } = await api.post('/students', payload)
    return data
  },
  async update(id, payload) {
    if (USE_MOCK) {
      await mockDelay()
      let updated = null
      setState((state) => ({
        ...state,
        students: state.students.map((item) => {
          if (item.id !== id) return item
          updated = { ...item, ...payload }
          return updated
        }),
      }))
      return updated
    }
    const { data } = await api.put(`/students/${id}`, payload)
    return data
  },
  async remove(id) {
    if (USE_MOCK) {
      await mockDelay()
      setState((state) => ({
        ...state,
        students: state.students.filter((item) => item.id !== id),
      }))
      return true
    }
    await api.delete(`/students/${id}`)
    return true
  },
}
