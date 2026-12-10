import api, { USE_MOCK, mockDelay } from './api'
import { getState, setState } from '../data/store'

function nextPrefixedId(items, prefix) {
  const nums = items.map((item) => Number(String(item.id).replace(/\D/g, ''))).filter(Boolean)
  const max = nums.length ? Math.max(...nums) : 0
  return `${prefix}${max + 1}`
}

export function suggestRooms(application, rooms, students) {
  const student = students.find((item) => item.id === application.studentId)
  if (!student) return []

  return rooms
    .filter((room) => room.status !== 'Maintenance')
    .filter((room) => room.occupied < room.capacity)
    .filter((room) => room.gender === student.gender)
    .map((room) => {
      const reasons = []
      let score = 10
      if (room.roomType === application.preferredRoomType) {
        score += 40
        reasons.push('matches the preferred room type')
      }
      if (room.block === application.preferredBlock) {
        score += 20
        reasons.push('is in the preferred block')
      }
      const available = room.capacity - room.occupied
      if (available > 0) {
        score += Math.min(available * 8, 24)
        reasons.push('has available capacity')
      }
      if (room.status === 'Available') {
        score += 6
      }
      return {
        room,
        score,
        reason: `Recommended because the room ${reasons.join(' and ')}.`,
      }
    })
    .sort((a, b) => b.score - a.score)
}

export const allocationService = {
  async getApplications() {
    if (USE_MOCK) {
      await mockDelay()
      return getState().applications
    }
    const { data } = await api.get('/applications')
    return data
  },
  async getAllocations() {
    if (USE_MOCK) {
      await mockDelay()
      return getState().allocations
    }
    const { data } = await api.get('/allocations')
    return data
  },
  async createApplication(payload) {
    if (USE_MOCK) {
      await mockDelay()
      const application = {
        id: nextPrefixedId(getState().applications, 'APP-'),
        status: 'Pending',
        submittedOn: new Date().toISOString().slice(0, 10),
        remarks: payload.remarks || 'Submitted from student portal (demo).',
        ...payload,
      }
      setState((state) => ({
        ...state,
        applications: [application, ...state.applications],
        students: state.students.map((student) =>
          student.id === payload.studentId
            ? { ...student, allocationStatus: student.roomId ? student.allocationStatus : 'Pending' }
            : student,
        ),
        activities: [
          {
            id: `ACT-${Date.now()}`,
            text: `${payload.studentId} submitted an accommodation application.`,
            time: new Date().toISOString(),
            type: 'application',
          },
          ...state.activities,
        ],
      }))
      return application
    }
    const { data } = await api.post('/applications', payload)
    return data
  },
  async updateApplication(id, payload) {
    if (USE_MOCK) {
      await mockDelay()
      let updated = null
      setState((state) => ({
        ...state,
        applications: state.applications.map((item) => {
          if (item.id !== id) return item
          updated = { ...item, ...payload }
          return updated
        }),
      }))
      return updated
    }
    const { data } = await api.put(`/applications/${id}`, payload)
    return data
  },
  async allocate({ applicationId, studentId, roomId, allocatedBy, notes }) {
    if (USE_MOCK) {
      await mockDelay(400)
      const state = getState()
      const room = state.rooms.find((item) => item.id === roomId)
      if (!room) throw new Error('Room not found.')
      if (room.status === 'Maintenance') throw new Error('Room is under maintenance.')
      if (room.occupied >= room.capacity) {
        throw new Error('Room has no available beds. Capacity checks will be enforced by Spring Boot.')
      }
      const allocation = {
        id: nextPrefixedId(state.allocations, 'ALC-'),
        studentId,
        roomId,
        allocatedOn: new Date().toISOString().slice(0, 10),
        allocatedBy,
        status: 'Active',
        notes: notes || 'Allocated from HostelHub demo workspace.',
      }
      setState((current) => ({
        ...current,
        allocations: [allocation, ...current.allocations],
        rooms: current.rooms.map((item) => {
          if (item.id !== roomId) return item
          const occupied = item.occupied + 1
          return {
            ...item,
            occupied,
            status: occupied >= item.capacity ? 'Occupied' : 'Available',
          }
        }),
        students: current.students.map((item) =>
          item.id === studentId
            ? { ...item, roomId, allocationStatus: 'Allocated' }
            : item,
        ),
        applications: current.applications.map((item) =>
          item.id === applicationId
            ? { ...item, status: 'Approved', remarks: `Allocated to ${roomId}.` }
            : item,
        ),
        activities: [
          {
            id: `ACT-${Date.now()}`,
            text: `${studentId} allocated to ${roomId}.`,
            time: new Date().toISOString(),
            type: 'allocation',
          },
          ...current.activities,
        ],
      }))
      return allocation
    }
    const { data } = await api.post('/allocations', { applicationId, studentId, roomId, notes })
    return data
  },
  async waitlist(applicationId) {
    if (USE_MOCK) {
      await mockDelay()
      setState((state) => ({
        ...state,
        applications: state.applications.map((item) =>
          item.id === applicationId
            ? { ...item, status: 'Waitlisted', remarks: 'No suitable room currently available.' }
            : item,
        ),
        students: state.students.map((student) => {
          const application = state.applications.find((item) => item.id === applicationId)
          if (!application || student.id !== application.studentId) return student
          return { ...student, allocationStatus: 'Waitlisted' }
        }),
      }))
      return true
    }
    const { data } = await api.post(`/applications/${applicationId}/waitlist`)
    return data
  },
  async reject(applicationId, remarks) {
    if (USE_MOCK) {
      await mockDelay()
      setState((state) => ({
        ...state,
        applications: state.applications.map((item) =>
          item.id === applicationId ? { ...item, status: 'Rejected', remarks } : item,
        ),
      }))
      return true
    }
    const { data } = await api.post(`/applications/${applicationId}/reject`, { remarks })
    return data
  },
}
