import api, { USE_MOCK, mockDelay } from './api'
import { getState } from '../data/store'
import { occupancyTrend, applicationTrend, feeCollectionTrend } from '../data/mockData'

export const dashboardService = {
  async getStats() {
    if (USE_MOCK) {
      await mockDelay()
      const { students, rooms, applications, complaints, fees } = getState()
      const occupiedBeds = rooms.reduce((sum, room) => sum + room.occupied, 0)
      const totalBeds = rooms.reduce((sum, room) => sum + room.capacity, 0)
      return {
        totalStudents: students.length,
        totalRooms: rooms.length,
        occupiedBeds,
        availableBeds: Math.max(totalBeds - occupiedBeds, 0),
        pendingApplications: applications.filter((item) => item.status === 'Pending').length,
        pendingComplaints: complaints.filter((item) => ['Submitted', 'In Progress'].includes(item.status)).length,
        pendingFees: fees.filter((item) => item.status !== 'Paid').length,
        occupancyTrend,
        applicationTrend,
        feeCollectionTrend,
      }
    }
    const { data } = await api.get('/dashboard/stats')
    return data
  },
}
