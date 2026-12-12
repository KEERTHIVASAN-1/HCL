import { BackendFeatureUnavailableError } from './featureUnavailable'

const unavailable = () => {
  throw new BackendFeatureUnavailableError('Notifications')
}

export const notificationService = {
  getAll: unavailable,
  markRead: unavailable,
  markAllRead: unavailable,
}
