import { useState } from 'react'
import { Navigate, useNavigate } from 'react-router-dom'
import { Building2, Eye, EyeOff } from 'lucide-react'
import { useAuth } from '../../context/AuthContext'
import { isEmail, minLength } from '../../utils/validators'
import FormField, { inputClass } from '../../components/forms/FormField'

const LOGIN_ROLES = [
  { value: 'ADMIN', label: 'Admin' },
  { value: 'WARDEN', label: 'Warden' },
  { value: 'STUDENT', label: 'Student' },
]

export default function LoginPage() {
  const { user, login, loading, error } = useAuth()
  const navigate = useNavigate()
  const [selectedRole, setSelectedRole] = useState('ADMIN')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [showPassword, setShowPassword] = useState(false)
  const [fieldErrors, setFieldErrors] = useState({})
  const [forgotMessage, setForgotMessage] = useState('')

  if (user) return <Navigate to="/dashboard" replace />

  const submit = async (event) => {
    event.preventDefault()
    setForgotMessage('')
    const nextErrors = {
      email: isEmail(email),
      password: minLength(password, 6, 'Password'),
    }
    setFieldErrors(nextErrors)
    if (nextErrors.email || nextErrors.password) return
    try {
      await login(email, password, selectedRole)
      navigate('/dashboard')
    } catch {
      /* error is stored in auth context */
    }
  }

  return (
    <div className="grid min-h-screen lg:grid-cols-2">
      <section className="hidden bg-navy-950 p-12 text-slate-200 lg:flex lg:flex-col lg:justify-between">
        <div className="flex items-center gap-3">
          <span className="rounded-xl bg-brand-600 p-2 text-white">
            <Building2 className="h-6 w-6" />
          </span>
          <div>
            <p className="text-lg font-semibold text-white">HostelHub</p>
            <p className="text-sm text-slate-400">Hostel Management System</p>
          </div>
        </div>
        <div>
          <h1 className="max-w-md text-3xl font-semibold leading-tight text-white">
            Manage live hostel blocks, rooms and student records.
          </h1>
          <p className="mt-4 max-w-md text-sm leading-6 text-slate-300">
            Sign in with an account provisioned by a HostelHub administrator.
          </p>
        </div>
        <p className="text-xs text-slate-500">Secure account access is managed by HostelHub administrators.</p>
      </section>
      <section className="flex items-center justify-center bg-slate-50 px-4 py-10">
        <div className="w-full max-w-md rounded-2xl border border-slate-200 bg-white p-8 shadow-card">
          <div className="mb-6 lg:hidden">
            <p className="text-lg font-semibold text-navy-900">HostelHub</p>
            <p className="text-sm text-slate-500">Hostel Management System</p>
          </div>
          <h2 className="text-xl font-semibold text-navy-900">
            {LOGIN_ROLES.find((role) => role.value === selectedRole)?.label} Login
          </h2>
          <p className="mt-1 text-sm text-slate-500">Use the account email and password provided by your administrator.</p>

          <form onSubmit={submit} className="mt-6 space-y-4">
            <FormField label="Email" error={fieldErrors.email}>
              <input className={inputClass} type="email" autoComplete="username" value={email} onChange={(event) => setEmail(event.target.value)} required />
            </FormField>
            <FormField label="Password" error={fieldErrors.password}>
              <div className="relative">
                <input
                  className={`${inputClass} pr-10`}
                  type={showPassword ? 'text' : 'password'}
                  autoComplete="current-password"
                  value={password}
                  onChange={(event) => setPassword(event.target.value)}
                  required
                />
                <button
                  type="button"
                  onClick={() => setShowPassword((value) => !value)}
                  className="absolute right-3 top-1/2 -translate-y-1/2 text-slate-400"
                >
                  {showPassword ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
                </button>
              </div>
            </FormField>
            <div className="flex items-center justify-between text-sm">
              <label className="flex items-center gap-2 text-slate-600">
                <input type="checkbox" disabled />
                Remember me (unavailable)
              </label>
              <button
                type="button"
                onClick={() => setForgotMessage('Contact a HostelHub administrator to reset your password.')}
                className="font-medium text-brand-700"
              >
                Forgot password
              </button>
            </div>
            {error ? <p className="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-700">{error}</p> : null}
            {forgotMessage ? <p className="rounded-lg bg-orange-50 px-3 py-2 text-sm text-orange-700">{forgotMessage}</p> : null}
            <button
              type="submit"
              disabled={loading}
              className="w-full rounded-lg bg-brand-600 py-2.5 text-sm font-semibold text-white hover:bg-brand-700 disabled:opacity-60"
            >
              {loading ? 'Signing in…' : 'Login'}
            </button>
          </form>
          <div className="mt-6 border-t border-slate-100 pt-4">
            <p className="text-sm font-medium text-slate-700">Login as</p>
            <div className="mt-3 grid grid-cols-3 gap-2">
              {LOGIN_ROLES.map((role) => {
                const isSelected = selectedRole === role.value
                return (
                  <button
                    key={role.value}
                    type="button"
                    aria-pressed={isSelected}
                    onClick={() => setSelectedRole(role.value)}
                    className={`rounded-lg border px-3 py-2 text-sm font-semibold transition ${
                      isSelected
                        ? 'border-brand-600 bg-brand-600 text-white'
                        : 'border-slate-200 bg-white text-navy-900 hover:border-brand-300'
                    }`}
                  >
                    {role.label}
                  </button>
                )
              })}
            </div>
          </div>
        </div>
      </section>
    </div>
  )
}
