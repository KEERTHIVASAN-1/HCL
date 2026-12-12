export class BackendFeatureUnavailableError extends Error {
  constructor(feature) {
    super(`${feature} is unavailable because its Spring Boot API has not been implemented.`)
    this.name = 'BackendFeatureUnavailableError'
  }
}
