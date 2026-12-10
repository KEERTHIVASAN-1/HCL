import api, { USE_MOCK, mockDelay } from './api'
import { demoAccounts } from '../data/mockData'

export const authService = {
  async login(email, password) {
    if (USE_MOCK) {
      await mockDelay(450)
      const account = demoAccounts.find(
        (item) => item.email.toLowerCase() === email.toLowerCase() && item.password === password,
      )
      if (!account) {
        throw new Error('Invalid email or password. Use a demo account listed on this page.')
      }
      const { password: _ignored, ...user } = account
      return {
        token: `demo-preview-token-${user.role.toLowerCase()}`,
        user,
        demo: true,
      }
    }
    const { data } = await api.post('/auth/login', { email, password })
    return data
  },
}
