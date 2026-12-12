import { createContext, useContext, useEffect, useMemo, useState } from 'react'
import { authService } from '../services/authService'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [session, setSession] = useState(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    localStorage.removeItem('hostelhub-demo-session')
    sessionStorage.removeItem('hostelhub-demo-session')
  }, [])

  const login = async (email, password) => {
    setLoading(true)
    setError('')
    try {
      const result = await authService.login(email, password)
      setSession(result)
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
  }

  const value = useMemo(
    () => ({
      user: session?.user || null,
      token: session?.token || null,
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
