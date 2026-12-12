import { BackendFeatureUnavailableError } from './featureUnavailable'

export const dashboardService = {
  async getStats() {
    throw new BackendFeatureUnavailableError('Dashboard reporting')
  },
}
