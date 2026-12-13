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
  const [saving, setSaving] = useState(false)
  const [message, setMessage] = useState('')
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

  const createAccount = async (event) => {
    event.preventDefault()
    setSaving(true)
    setAccountsError('')
    setMessage('')
    try {
      await accountService.create({
        email: role === 'STUDENT' ? selectedStudent.email : email,
        displayName: role === 'STUDENT' ? selectedStudent.name : displayName,
        password,
        role,
        studentId: role === 'STUDENT' ? Number(studentId) : null,
      })
      setPassword('')
      setEmail('')
      setDisplayName('')
      setStudentId('')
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
          <form onSubmit={createAccount} className="mt-5 grid gap-4 sm:grid-cols-2">
            <FormField label="Role">
              <select className={inputClass} value={role} onChange={(event) => setRole(event.target.value)}>
                <option value="STUDENT">Student</option>
                <option value="WARDEN">Warden</option>
                <option value="ADMIN">Administrator</option>
              </select>
            </FormField>
            {role === 'STUDENT' ? (
              <FormField label="Student record">
                <select className={inputClass} value={studentId} onChange={(event) => setStudentId(event.target.value)} required>
                  <option value="">Select a student</option>
                  {students.filter((student) => !linkedStudentIds.has(String(student.id))).map((student) => (
                    <option key={student.id} value={student.id}>{student.studentNumber} · {student.name}</option>
                  ))}
                </select>
              </FormField>
            ) : (
              <>
                <FormField label="Account name">
                  <input className={inputClass} value={displayName} onChange={(event) => setDisplayName(event.target.value)} maxLength={100} required />
                </FormField>
                <FormField label="Email">
                  <input className={inputClass} type="email" value={email} onChange={(event) => setEmail(event.target.value)} maxLength={255} required />
                </FormField>
              </>
            )}
            <FormField label="Temporary password (12–72 characters)">
              <input className={inputClass} type="password" autoComplete="new-password" value={password} onChange={(event) => setPassword(event.target.value)} minLength={12} maxLength={72} required />
            </FormField>
            <button type="submit" disabled={saving || accountsLoading || (role === 'STUDENT' && !students.length)} className="w-fit rounded-lg bg-brand-600 px-4 py-2 text-sm font-semibold text-white disabled:opacity-60">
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
