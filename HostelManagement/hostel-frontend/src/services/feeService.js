import api, { USE_MOCK, mockDelay } from './api'
import { getState, setState } from '../data/store'

export const feeService = {
  async getAll() {
    if (USE_MOCK) {
      await mockDelay()
      return getState().fees
    }
    const { data } = await api.get('/fees')
    return data
  },
  async recordPayment(id, payload) {
    if (USE_MOCK) {
      await mockDelay()
      let updated = null
      setState((state) => ({
        ...state,
        fees: state.fees.map((item) => {
          if (item.id !== id) return item
          updated = {
            ...item,
            status: 'Paid',
            paymentDate: payload.paymentDate || new Date().toISOString().slice(0, 10),
            method: payload.method || 'UPI',
          }
          return updated
        }),
        activities: [
          {
            id: `ACT-${Date.now()}`,
            text: `Payment recorded for fee ${id}.`,
            time: new Date().toISOString(),
            type: 'fee',
          },
          ...state.activities,
        ],
      }))
      return updated
    }
    const { data } = await api.post(`/fees/${id}/payments`, payload)
    return data
  },
  async create(payload) {
    if (USE_MOCK) {
      await mockDelay()
      const nums = getState().fees.map((item) => Number(String(item.id).replace(/\D/g, '')))
      const fee = {
        id: `FEE-${Math.max(...nums, 4400) + 1}`,
        paymentDate: payload.status === 'Paid' ? payload.paymentDate || new Date().toISOString().slice(0, 10) : null,
        method: payload.method || '',
        ...payload,
      }
      setState((state) => ({ ...state, fees: [fee, ...state.fees] }))
      return fee
    }
    const { data } = await api.post('/fees', payload)
    return data
  },
}
