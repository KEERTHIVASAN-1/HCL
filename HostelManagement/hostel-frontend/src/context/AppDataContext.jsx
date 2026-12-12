import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { getState, setState as setStoreState, subscribe } from '../data/store'
import { hostelBlockService } from '../services/hostelBlockService'
import { roomService } from '../services/roomService'
import { studentService } from '../services/studentService'

const AppDataContext = createContext(null)

const initialResourceStatus = {
  students: { loading: true, error: '' },
  rooms: { loading: true, error: '' },
  hostelBlocks: { loading: true, error: '' },
}

export function AppDataProvider({ children }) {
  const [data, setData] = useState(getState())
  const [resources, setResources] = useState(initialResourceStatus)

  useEffect(() => subscribe(setData), [])

  const loadResource = useCallback(async (resource, loader) => {
    setResources((current) => ({
      ...current,
      [resource]: { loading: true, error: '' },
    }))

    try {
      const records = await loader()
      if (!Array.isArray(records)) {
        throw new Error(`The backend returned an invalid ${resource} response.`)
      }
      setStoreState((current) => ({ ...current, [resource]: records }))
      setResources((current) => ({
        ...current,
        [resource]: { loading: false, error: '' },
      }))
      return true
    } catch (error) {
      setResources((current) => ({
        ...current,
        [resource]: {
          loading: false,
          error: error.message || `Unable to load ${resource}.`,
        },
      }))
      return false
    }
  }, [])

  const refresh = useMemo(
    () => ({
      students: () => loadResource('students', () => studentService.getAll()),
      rooms: () => loadResource('rooms', () => roomService.getAll()),
      hostelBlocks: () => loadResource('hostelBlocks', () => hostelBlockService.getAll()),
      all: () => Promise.all([
        loadResource('students', () => studentService.getAll()),
        loadResource('rooms', () => roomService.getAll()),
        loadResource('hostelBlocks', () => hostelBlockService.getAll()),
      ]),
    }),
    [loadResource],
  )

  useEffect(() => {
    refresh.all()
  }, [refresh])

  const lookups = useMemo(() => {
    const studentMap = Object.fromEntries(
      data.students.flatMap((item) => [
        [String(item.id), item],
        ...(item.studentNumber ? [[item.studentNumber, item]] : []),
      ]),
    )
    const roomMap = Object.fromEntries(data.rooms.map((item) => [String(item.id), item]))
    return { studentMap, roomMap }
  }, [data.students, data.rooms])

  return (
    <AppDataContext.Provider value={{ ...data, ...lookups, resources, refresh }}>
      {children}
    </AppDataContext.Provider>
  )
}

export function useAppData() {
  const ctx = useContext(AppDataContext)
  if (!ctx) throw new Error('useAppData must be used within AppDataProvider')
  return ctx
}
