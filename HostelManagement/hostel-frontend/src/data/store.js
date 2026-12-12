const emptyState = () => ({
  students: [],
  rooms: [],
  hostelBlocks: [],
  fees: [],
  complaints: [],
  applications: [],
  allocations: [],
  notifications: [],
  activities: [],
})

let state = emptyState()
const listeners = new Set()

export function getState() {
  return state
}

export function setState(updater) {
  const next = typeof updater === 'function' ? updater(state) : updater
  state = next
  listeners.forEach((listener) => listener(state))
  return state
}

export function subscribe(listener) {
  listeners.add(listener)
  return () => listeners.delete(listener)
}

export function resetStore() {
  state = emptyState()
  listeners.forEach((listener) => listener(state))
}
