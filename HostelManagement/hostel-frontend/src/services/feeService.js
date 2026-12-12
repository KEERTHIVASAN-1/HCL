import { BackendFeatureUnavailableError } from './featureUnavailable'

const unavailable = () => {
  throw new BackendFeatureUnavailableError('Fees and payments')
}

export const feeService = {
  getAll: unavailable,
  recordPayment: unavailable,
  create: unavailable,
}
