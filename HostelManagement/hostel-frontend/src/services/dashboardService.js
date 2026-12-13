import api from './api'

export const dashboardService = {
  async getSummary() {
    const { data } = await api.get('/dashboard/summary')
    return data
  },
  async getOccupancyByBlock() {
    const { data } = await api.get('/dashboard/occupancy-by-block')
    return data
  },
}
