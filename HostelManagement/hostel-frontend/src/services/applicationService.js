import api from './api'

export const applicationService = {
  async getAll() {
    const { data } = await api.get('/applications')
    return data
  },
  async getById(id) {
    const { data } = await api.get(`/applications/${id}`)
    return data
  },
  async create(payload) {
    const { data } = await api.post('/applications', payload)
    return data
  },
  async review(id, status, reviewNote) {
    const { data } = await api.patch(`/applications/${id}/review`, { status, reviewNote })
    return data
  },
}
