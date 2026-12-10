import { cloneInitialState } from './mockData'

let state = cloneInitialState()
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
  state = cloneInitialState()
  listeners.forEach((listener) => listener(state))
}
