import { BackendFeatureUnavailableError } from './featureUnavailable'

export const authService = {
  async login() {
    throw new BackendFeatureUnavailableError('Authentication')
  },
}
