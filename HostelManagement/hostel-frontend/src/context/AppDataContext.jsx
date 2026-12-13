import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { getState, setState as setStoreState, subscribe } from '../data/store'
import { hostelBlockService } from '../services/hostelBlockService'
import { roomService } from '../services/roomService'
import { studentService } from '../services/studentService'
import { useAuth } from './AuthContext'

const AppDataContext = createContext(null)

const initialResourceStatus = {
  students: { loading: true, error: '' },
  rooms: { loading: true, error: '' },
  hostelBlocks: { loading: true, error: '' },
}

export function AppDataProvider({ children }) {
  const { user } = useAuth()
  const [data, setData] = useState(getState())
  const [resources, setResources] = useState(initialResourceStatus)
  const [roommates, setRoommates] = useState([])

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

  const loadStudents = useCallback(
    () => loadResource('students', async () => {
        if (user?.role !== 'STUDENT') return studentService.getAll()
        const student = await studentService.getMe()
        const roomStudents = student.roomId
          ? await roomService.getStudents(student.roomId)
          : []
        setRoommates(roomStudents.filter((item) => String(item.id) !== String(student.id)))
        return [student]
      }),
    [loadResource, user],
  )

  const loadRooms = useCallback(
    () => loadResource('rooms', async () => {
        if (user?.role !== 'STUDENT') return roomService.getAll()
        const room = await studentService.getMyRoom()
        return room ? [room] : []
      }),
    [loadResource, user],
  )

  const refresh = useMemo(
    () => ({
      students: loadStudents,
      rooms: loadRooms,
      hostelBlocks: () => loadResource('hostelBlocks', () => hostelBlockService.getAll()),
      all: () => user
        ? Promise.all([
          loadStudents(),
          loadRooms(),
          loadResource('hostelBlocks', () => hostelBlockService.getAll()),
        ])
        : Promise.resolve([]),
    }),
    [loadResource, loadStudents, loadRooms, user],
  )

  useEffect(() => {
    if (user) {
      refresh.all()
    } else {
      setStoreState({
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
      setRoommates([])
    }
  }, [refresh, user])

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
    <AppDataContext.Provider value={{ ...data, ...lookups, roommates, resources, refresh }}>
      {children}
    </AppDataContext.Provider>
  )
}

export function useAppData() {
  const ctx = useContext(AppDataContext)
  if (!ctx) throw new Error('useAppData must be used within AppDataProvider')
  return ctx
}
