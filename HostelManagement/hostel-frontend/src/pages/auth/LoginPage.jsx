import { useState } from 'react'
import { Navigate, useNavigate } from 'react-router-dom'
import { Building2, Eye, EyeOff } from 'lucide-react'
import { useAuth } from '../../context/AuthContext'
import { demoAccounts } from '../../data/mockData'
import { DEMO_NOTICE } from '../../utils/constants'
import { isEmail, minLength } from '../../utils/validators'
import FormField, { inputClass } from '../../components/forms/FormField'

export default function LoginPage() {
  const { user, login, loading, error, setError } = useAuth()
  const navigate = useNavigate()
  const [email, setEmail] = useState('admin@hostelhub.edu')
  const [password, setPassword] = useState('demo123')
  const [remember, setRemember] = useState(true)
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
      await login(email, password, remember)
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
            A focused operations workspace for hostel administration.
          </h1>
          <p className="mt-4 max-w-md text-sm leading-6 text-slate-300">
            Track occupancy, allocate rooms, handle complaints and review fees from one professional console. Role-based access keeps student, warden and admin work clearly separated.
          </p>
        </div>
        <p className="text-xs text-slate-500">Prepared for Spring Boot + JWT backend integration.</p>
      </section>

      <section className="flex items-center justify-center bg-slate-50 px-4 py-10">
        <div className="w-full max-w-md rounded-2xl border border-slate-200 bg-white p-8 shadow-card">
          <div className="mb-6 lg:hidden">
            <p className="text-lg font-semibold text-navy-900">HostelHub</p>
            <p className="text-sm text-slate-500">Hostel Management System</p>
          </div>
          <h2 className="text-xl font-semibold text-navy-900">Sign in</h2>
          <p className="mt-1 text-sm text-slate-500">Use a demo account to preview the role-based workspace.</p>

          <form onSubmit={submit} className="mt-6 space-y-4">
            <FormField label="Email" error={fieldErrors.email}>
              <input className={inputClass} value={email} onChange={(event) => setEmail(event.target.value)} />
            </FormField>
            <FormField label="Password" error={fieldErrors.password}>
              <div className="relative">
                <input
                  className={`${inputClass} pr-10`}
                  type={showPassword ? 'text' : 'password'}
                  value={password}
                  onChange={(event) => setPassword(event.target.value)}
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
                <input type="checkbox" checked={remember} onChange={(event) => setRemember(event.target.checked)} />
                Remember me
              </label>
              <button
                type="button"
                onClick={() => setForgotMessage('Password reset is UI-only. Connect Spring Security later.')}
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

          <div className="mt-6">
            <p className="text-xs font-semibold uppercase tracking-wide text-slate-400">Demo accounts</p>
            <div className="mt-2 space-y-2">
              {demoAccounts.map((account) => (
                <button
                  key={account.email}
                  type="button"
                  onClick={() => {
                    setEmail(account.email)
                    setPassword(account.password)
                    setError('')
                  }}
                  className="flex w-full items-center justify-between rounded-lg border border-slate-200 px-3 py-2 text-left text-sm hover:bg-slate-50"
                >
                  <span>
                    <span className="block font-medium text-navy-900">{account.role}</span>
                    <span className="text-xs text-slate-500">{account.email}</span>
                  </span>
                  <span className="text-xs text-slate-400">password: demo123</span>
                </button>
              ))}
            </div>
            <p className="mt-4 text-xs leading-5 text-slate-500">{DEMO_NOTICE}</p>
          </div>
        </div>
      </section>
    </div>
  )
}
