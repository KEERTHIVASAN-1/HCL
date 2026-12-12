import { BackendFeatureUnavailableError } from './featureUnavailable'

const unavailable = () => {
  throw new BackendFeatureUnavailableError('Accommodation applications and allocation history')
}

export const allocationService = {
  getApplications: unavailable,
  getAllocations: unavailable,
  createApplication: unavailable,
  updateApplication: unavailable,
  allocate: unavailable,
  waitlist: unavailable,
  reject: unavailable,
}
