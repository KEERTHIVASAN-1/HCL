import { createContext, useContext, useEffect, useMemo, useState } from 'react'
import { getState, subscribe } from '../data/store'

const AppDataContext = createContext(null)

export function AppDataProvider({ children }) {
  const [data, setData] = useState(getState())

  useEffect(() => subscribe(setData), [])

  const lookups = useMemo(() => {
    const studentMap = Object.fromEntries(data.students.map((item) => [item.id, item]))
    const roomMap = Object.fromEntries(data.rooms.map((item) => [item.id, item]))
    return { studentMap, roomMap }
  }, [data.students, data.rooms])

  return (
    <AppDataContext.Provider value={{ ...data, ...lookups }}>
      {children}
    </AppDataContext.Provider>
  )
}

export function useAppData() {
  const ctx = useContext(AppDataContext)
  if (!ctx) throw new Error('useAppData must be used within AppDataProvider')
  return ctx
}
