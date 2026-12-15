import { useCallback, useEffect, useState } from 'react'
import PageHeader from '../../components/common/PageHeader'
import ErrorState from '../../components/common/ErrorState'
import LoadingState from '../../components/common/LoadingState'
import EmptyState from '../../components/common/EmptyState'
import FormField, { inputClass } from '../../components/forms/FormField'
import { useAuth } from '../../context/AuthContext'
import { useAppData } from '../../context/AppDataContext'
import { accountService } from '../../services/accountService'
import { API_BASE_URL } from '../../services/api'
import { isEmail } from '../../utils/validators'

export default function SettingsPage() {
  const { user } = useAuth()
  const { students, resources, refresh } = useAppData()
  const [accounts, setAccounts] = useState([])
  const [accountsLoading, setAccountsLoading] = useState(true)
  const [accountsError, setAccountsError] = useState('')
  const [requestVersion, setRequestVersion] = useState(0)
  const [role, setRole] = useState('STUDENT')
  const [studentId, setStudentId] = useState('')
  const [email, setEmail] = useState('')
  const [displayName, setDisplayName] = useState('')
  const [password, setPassword] = useState('')
  const [confirmPassword, setConfirmPassword] = useState('')
  const [saving, setSaving] = useState(false)
  const [message, setMessage] = useState('')
  const [formErrors, setFormErrors] = useState({})
  const [passwords, setPasswords] = useState({})

  const loadAccounts = useCallback(async () => {
    if (user?.role !== 'ADMIN') return
    try {
      const records = await accountService.getAll()
      if (!Array.isArray(records)) throw new Error('The backend returned an invalid account response.')
      setAccounts(records)
      setAccountsError('')
    } catch (error) {
      setAccountsError(error.message)
    } finally {
      setAccountsLoading(false)
    }
  }, [user])

  useEffect(() => {
    loadAccounts()
  }, [loadAccounts, requestVersion])

  const linkedStudentIds = new Set(accounts.map((account) => String(account.studentId)).filter(Boolean))
  const availableStudents = students.filter(
    (student) => !linkedStudentIds.has(String(student.id)),
  )
  const selectedStudent = availableStudents.find(
    (student) => String(student.id) === studentId,
  )

  const validateAccountForm = () => {
    const errors = {}
    if (role === 'STUDENT' && !selectedStudent) {
      errors.studentId = 'Select an existing student without an account.'
    }
    if (role !== 'STUDENT' && !displayName.trim()) {
      errors.displayName = 'Account name is required.'
    } else if (role !== 'STUDENT' && displayName.length > 100) {
      errors.displayName = 'Account name must be 100 characters or fewer.'
    }
    if (!email.trim()) {
      errors.email = 'Email is required.'
    } else if (email.trim().length > 255) {
      errors.email = 'Email must be 255 characters or fewer.'
    } else {
      errors.email = isEmail(email.trim())
    }
    if (!password.trim()) {
      errors.password = 'Password is required.'
    } else if (password.length < 12 || password.length > 72) {
      errors.password = 'Password must be between 12 and 72 characters.'
    }
    if (confirmPassword !== password) {
      errors.confirmPassword = 'Passwords do not match.'
    }
    setFormErrors(errors)
    return Object.values(errors).some(Boolean)
  }

  const handleStudentChange = (event) => {
    const nextStudentId = event.target.value
    const nextStudent = availableStudents.find(
      (student) => String(student.id) === nextStudentId,
    )
    setStudentId(nextStudentId)
    setEmail(nextStudent?.email || '')
    setFormErrors((current) => ({ ...current, studentId: '', email: '' }))
  }

  const createAccount = async (event) => {
    event.preventDefault()
    setAccountsError('')
    setMessage('')
    if (validateAccountForm()) return

    setSaving(true)
    try {
      await accountService.create({
        email: email.trim(),
        displayName: role === 'STUDENT' ? selectedStudent.name : displayName.trim(),
        password,
        role,
        studentId: role === 'STUDENT' ? selectedStudent.id : null,
      })
      setPassword('')
      setConfirmPassword('')
      setEmail('')
      setDisplayName('')
      setStudentId('')
      setFormErrors({})
      setMessage('Account created successfully.')
      setRequestVersion((value) => value + 1)
    } catch (error) {
      setAccountsError(error.message)
    } finally {
      setSaving(false)
    }
  }

  const resetPassword = async (accountId) => {
    setSaving(true)
    setAccountsError('')
    setMessage('')
    try {
      await accountService.changePassword(accountId, passwords[accountId])
      setPasswords((current) => ({ ...current, [accountId]: '' }))
      setMessage('Password updated; existing sessions for that account were revoked.')
    } catch (error) {
      setAccountsError(error.message)
    } finally {
      setSaving(false)
    }
  }

  return (
    <div>
      <PageHeader title="Settings" description="Workspace and integration details for the HostelHub frontend." />
      <div className="grid gap-4 lg:grid-cols-2">
        <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-card">
          <h2 className="text-sm font-semibold text-navy-900">Signed-in profile</h2>
          <dl className="mt-4 space-y-3 text-sm">
            <Row label="Name" value={user?.name} />
            <Row label="Email" value={user?.email} />
            <Row label="Role" value={user?.role} />
          </dl>
        </section>
        <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-card">
          <h2 className="text-sm font-semibold text-navy-900">Backend integration</h2>
          <dl className="mt-4 space-y-3 text-sm">
            <Row label="API base URL" value={API_BASE_URL} />
            <Row label="Student, room and block data" value="Loaded from Spring Boot APIs" />
            <Row label="Authentication" value="Backend-managed account and role" />
          </dl>
          <p className="mt-4 text-sm text-slate-500">
            Fees, applications, complaints, notifications and dashboard values are retrieved from backend APIs. Room allocation history is not stored.
          </p>
        </section>
      </div>
      {user?.role === 'ADMIN' ? (
        <section className="mt-6 rounded-xl border border-slate-200 bg-white p-5 shadow-card">
          <h2 className="text-sm font-semibold text-navy-900">Account management</h2>
          <p className="mt-1 text-sm text-slate-500">Create accounts and reset passwords. Student login accounts are linked to existing student records.</p>
          {resources.students.error ? <div className="mt-4"><ErrorState message={resources.students.error} onRetry={refresh.students} /></div> : null}
          {accountsError ? <div className="mt-4"><ErrorState message={accountsError} onRetry={() => setRequestVersion((value) => value + 1)} /></div> : null}
          {message ? <p className="mt-4 rounded-lg bg-emerald-50 px-3 py-2 text-sm text-emerald-800">{message}</p> : null}
          <form noValidate onSubmit={createAccount} className="mt-5 grid gap-4 sm:grid-cols-2">
            <FormField label="Role">
              <select className={inputClass} value={role} onChange={(event) => {
                const nextRole = event.target.value
                setRole(nextRole)
                setStudentId('')
                if (nextRole === 'STUDENT' || role === 'STUDENT') setEmail('')
                setFormErrors({})
              }}>
                <option value="STUDENT">Student</option>
                <option value="WARDEN">Warden</option>
                <option value="ADMIN">Administrator</option>
              </select>
            </FormField>
            {role === 'STUDENT' ? (
              <FormField label="Student record" error={formErrors.studentId}>
                <select
                  className={inputClass}
                  value={studentId}
                  onChange={handleStudentChange}
                  disabled={resources.students.loading || !availableStudents.length}
                  aria-invalid={Boolean(formErrors.studentId)}
                >
                  <option value="">Select a student</option>
                  {availableStudents.map((student) => (
                    <option key={student.id} value={student.id}>{student.studentNumber} · {student.name}</option>
                  ))}
                </select>
                {!resources.students.loading && !availableStudents.length ? (
                  <span className="mt-1 block text-xs text-slate-500">No students without an account are available.</span>
                ) : null}
              </FormField>
            ) : (
              <FormField label="Account name" error={formErrors.displayName}>
                <input
                  className={inputClass}
                  value={displayName}
                  onChange={(event) => setDisplayName(event.target.value)}
                  maxLength={100}
                />
              </FormField>
            )}
            {role === 'STUDENT' && selectedStudent ? (
              <div className="rounded-lg border border-slate-100 bg-slate-50 p-3 text-sm text-slate-600 sm:col-span-2">
                <p><span className="font-medium text-navy-900">Student name:</span> {selectedStudent.name}</p>
                <p><span className="font-medium text-navy-900">Student ID:</span> {selectedStudent.studentNumber}</p>
                <p><span className="font-medium text-navy-900">Student record ID:</span> {selectedStudent.id}</p>
                <p><span className="font-medium text-navy-900">Registered email:</span> {selectedStudent.email}</p>
              </div>
            ) : null}
            <FormField label={role === 'STUDENT' ? 'Login email' : 'Email'} error={formErrors.email}>
              <input
                className={inputClass}
                type="email"
                value={email}
                onChange={(event) => {
                  setEmail(event.target.value)
                  setFormErrors((current) => ({ ...current, email: '' }))
                }}
                maxLength={255}
              />
            </FormField>
            <FormField label="Initial password (12–72 characters)" error={formErrors.password}>
              <input
                className={inputClass}
                type="password"
                autoComplete="new-password"
                value={password}
                onChange={(event) => {
                  setPassword(event.target.value)
                  setFormErrors((current) => ({ ...current, password: '', confirmPassword: '' }))
                }}
                minLength={12}
                maxLength={72}
              />
            </FormField>
            <FormField label="Confirm password" error={formErrors.confirmPassword}>
              <input
                className={inputClass}
                type="password"
                autoComplete="new-password"
                value={confirmPassword}
                onChange={(event) => {
                  setConfirmPassword(event.target.value)
                  setFormErrors((current) => ({ ...current, confirmPassword: '' }))
                }}
              />
            </FormField>
            <button
              type="submit"
              disabled={saving || accountsLoading || (role === 'STUDENT' && (resources.students.loading || !availableStudents.length))}
              className="w-fit rounded-lg bg-brand-600 px-4 py-2 text-sm font-semibold text-white disabled:opacity-60"
            >
              {saving ? 'Saving…' : 'Create account'}
            </button>
          </form>

          <h3 className="mt-7 text-sm font-semibold text-navy-900">Existing accounts</h3>
          {accountsLoading ? <LoadingState label="Loading accounts…" /> : null}
          {!accountsLoading && !accountsError && !accounts.length ? <EmptyState title="No accounts configured" description="Provide bootstrap administrator environment variables before creating managed accounts." /> : null}
          {!accountsLoading && !accountsError && accounts.length ? (
            <div className="mt-3 space-y-3">
              {accounts.map((account) => (
                <div key={account.id} className="grid gap-3 rounded-lg border border-slate-100 p-3 sm:grid-cols-[1fr_1fr_auto] sm:items-end">
                  <div><p className="font-medium text-navy-900">{account.name}</p><p className="text-sm text-slate-500">{account.email} · {account.role}</p></div>
                  <FormField label="New password">
                    <input className={inputClass} type="password" autoComplete="new-password" minLength={12} maxLength={72} value={passwords[account.id] || ''} onChange={(event) => setPasswords((current) => ({ ...current, [account.id]: event.target.value }))} />
                  </FormField>
                  <button type="button" disabled={saving || !passwords[account.id]} onClick={() => resetPassword(account.id)} className="rounded-lg border border-slate-200 px-3 py-2.5 text-sm font-semibold text-navy-900 disabled:opacity-50">Reset password</button>
                </div>
              ))}
            </div>
          ) : null}
        </section>
      ) : null}
    </div>
  )
}

function Row({ label, value }) {
  return (
    <div className="flex items-center justify-between gap-3 border-b border-slate-100 pb-2">
      <dt className="text-slate-500">{label}</dt>
      <dd className="font-medium text-navy-900">{value}</dd>
    </div>
  )
}
