import { BackendFeatureUnavailableError } from './featureUnavailable'

const unavailable = () => {
  throw new BackendFeatureUnavailableError('Complaints')
}

export const complaintService = {
  getAll: unavailable,
  create: unavailable,
  update: unavailable,
}
