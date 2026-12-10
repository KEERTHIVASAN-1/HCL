import api, { USE_MOCK, mockDelay } from './api'
import { getState, setState } from '../data/store'

export const complaintService = {
  async getAll() {
    if (USE_MOCK) {
      await mockDelay()
      return getState().complaints
    }
    const { data } = await api.get('/complaints')
    return data
  },
  async create(payload) {
    if (USE_MOCK) {
      await mockDelay()
      const nums = getState().complaints.map((item) => Number(String(item.id).replace(/\D/g, '')))
      const complaint = {
        id: `CMP-${Math.max(...nums, 3300) + 1}`,
        submittedOn: new Date().toISOString().slice(0, 10),
        assignedWarden: 'Arun Krishnan',
        status: 'Submitted',
        resolutionNotes: '',
        ...payload,
      }
      setState((state) => ({
        ...state,
        complaints: [complaint, ...state.complaints],
        activities: [
          {
            id: `ACT-${Date.now()}`,
            text: `${payload.studentId} submitted complaint ${complaint.id}.`,
            time: new Date().toISOString(),
            type: 'complaint',
          },
          ...state.activities,
        ],
      }))
      return complaint
    }
    const { data } = await api.post('/complaints', payload)
    return data
  },
  async update(id, payload) {
    if (USE_MOCK) {
      await mockDelay()
      let updated = null
      setState((state) => ({
        ...state,
        complaints: state.complaints.map((item) => {
          if (item.id !== id) return item
          updated = { ...item, ...payload }
          return updated
        }),
        activities: [
          {
            id: `ACT-${Date.now()}`,
            text: `Complaint ${id} updated to ${payload.status || 'revised notes'}.`,
            time: new Date().toISOString(),
            type: 'complaint',
          },
          ...state.activities,
        ],
      }))
      return updated
    }
    const { data } = await api.put(`/complaints/${id}`, payload)
    return data
  },
}
