import { createContext, useContext, useEffect, useMemo, useState } from 'react'
import { authService } from '../services/authService'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [session, setSession] = useState(null)
  const [loading, setLoading] = useState(
    () => Boolean(sessionStorage.getItem('hostelhub-access-token')),
  )
  const [error, setError] = useState('')

  useEffect(() => {
    localStorage.removeItem('hostelhub-demo-session')
    sessionStorage.removeItem('hostelhub-demo-session')
    const token = sessionStorage.getItem('hostelhub-access-token')
    if (!token) {
      return
    }

    let active = true
    authService.getCurrentUser()
      .then((user) => {
        if (active) setSession({ token, user })
      })
      .catch(() => {
        sessionStorage.removeItem('hostelhub-access-token')
        if (active) setSession(null)
      })
      .finally(() => {
        if (active) setLoading(false)
      })
    return () => {
      active = false
    }
  }, [])

  const login = async (email, password, expectedRole) => {
    setLoading(true)
    setError('')
    try {
      const result = await authService.login(email, password)
      if (expectedRole && result.user?.role !== expectedRole) {
        const roleNames = { ADMIN: 'Admin', WARDEN: 'Warden', STUDENT: 'Student' }
        const actualRole = roleNames[result.user?.role] || 'unknown'
        const expectedRoleName = roleNames[expectedRole] || expectedRole
        const mismatchMessage = `This account is registered as ${actualRole}, not ${expectedRoleName}.`
        try {
          await authService.logout()
        } catch (logoutError) {
          throw new Error(`${mismatchMessage} The backend session could not be revoked: ${logoutError.message}`)
        }
        throw new Error(mismatchMessage)
      }
      setSession(result)
      return result
    } catch (err) {
      setError(err.message)
      throw err
    } finally {
      setLoading(false)
    }
  }

  const logout = async () => {
    try {
      await authService.logout()
    } catch (err) {
      setError(err.message)
    } finally {
      setSession(null)
      sessionStorage.removeItem('hostelhub-access-token')
    }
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
