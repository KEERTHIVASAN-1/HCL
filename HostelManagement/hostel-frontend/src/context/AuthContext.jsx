import { createContext, useContext, useMemo, useState } from 'react'
import { authService } from '../services/authService'

const SESSION_KEY = 'hostelhub-demo-session'
const AuthContext = createContext(null)

function readSession() {
  const raw = localStorage.getItem(SESSION_KEY) || sessionStorage.getItem(SESSION_KEY)
  if (!raw) return null
  try {
    return JSON.parse(raw)
  } catch {
    localStorage.removeItem(SESSION_KEY)
    return null
  }
}

export function AuthProvider({ children }) {
  const [session, setSession] = useState(readSession)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  const login = async (email, password, remember) => {
    setLoading(true)
    setError('')
    try {
      const result = await authService.login(email, password)
      const next = { ...result, remembered: remember }
      setSession(next)
      localStorage.removeItem(SESSION_KEY)
      sessionStorage.removeItem(SESSION_KEY)
      if (remember) localStorage.setItem(SESSION_KEY, JSON.stringify(next))
      else sessionStorage.setItem(SESSION_KEY, JSON.stringify(next))
      return result
    } catch (err) {
      setError(err.message)
      throw err
    } finally {
      setLoading(false)
    }
  }

  const logout = () => {
    setSession(null)
    localStorage.removeItem(SESSION_KEY)
    sessionStorage.removeItem(SESSION_KEY)
  }

  const value = useMemo(
    () => ({
      user: session?.user || null,
      token: session?.token || null,
      isDemo: Boolean(session?.demo),
      loading,
      error,
      setError,
      login,
      logout,
    }),
    [session, loading, error],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth must be used within AuthProvider')
  return ctx
}
