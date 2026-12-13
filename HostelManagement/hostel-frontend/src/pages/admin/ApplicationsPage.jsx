import { useCallback, useEffect, useState } from 'react'
import PageHeader from '../../components/common/PageHeader'
import EmptyState from '../../components/common/EmptyState'
import ErrorState from '../../components/common/ErrorState'
import LoadingState from '../../components/common/LoadingState'
import FormField, { inputClass } from '../../components/forms/FormField'
import { applicationService } from '../../services/applicationService'

export default function ApplicationsPage() {
  const [applications, setApplications] = useState([])
  const [reviewNotes, setReviewNotes] = useState({})
  const [loading, setLoading] = useState(true)
  const [savingId, setSavingId] = useState(null)
  const [error, setError] = useState('')
  const [actionError, setActionError] = useState('')
  const [message, setMessage] = useState('')
  const [requestVersion, setRequestVersion] = useState(0)

  const loadApplications = useCallback(async () => {
    try {
      const records = await applicationService.getAll()
      if (!Array.isArray(records)) throw new Error('The backend returned an invalid application response.')
      setApplications(records)
    } catch (requestError) {
      setError(requestError.message)
    } finally {
      setLoading(false)
    }
  }, [])

  const retry = () => {
    setLoading(true)
    setError('')
    setRequestVersion((value) => value + 1)
  }

  useEffect(() => {
    loadApplications()
  }, [loadApplications, requestVersion])

  const review = async (application, status) => {
    setSavingId(application.id)
    setActionError('')
    setMessage('')
    try {
      await applicationService.review(
        application.id,
        status,
        reviewNotes[application.id] || null,
      )
      setMessage(`Application ${application.id} ${status.toLowerCase()}.`)
      setLoading(true)
      setRequestVersion((value) => value + 1)
    } catch (requestError) {
      setActionError(requestError.message)
    } finally {
      setSavingId(null)
    }
  }

  return (
    <div>
      <PageHeader title="Accommodation applications" description="Review current student accommodation requests. Approval does not automatically assign a room." />
      {actionError ? <div className="mb-4"><ErrorState message={actionError} /></div> : null}
      {message ? <p className="mb-4 rounded-lg bg-emerald-50 px-3 py-2 text-sm text-emerald-800">{message}</p> : null}
      {error ? <ErrorState message={error} onRetry={retry} /> : null}
      {loading ? <LoadingState label="Loading applications…" /> : null}
      {!loading && !error && !applications.length ? (
        <section className="rounded-xl border border-slate-200 bg-white shadow-card">
          <EmptyState title="No applications submitted" description="Student accommodation requests will appear here when submitted." />
        </section>
      ) : null}
      {!loading && !error && applications.length ? (
        <div className="space-y-3">
          {applications.map((application) => (
            <article key={application.id} className="rounded-xl border border-slate-200 bg-white p-5 shadow-card">
              <div className="flex flex-wrap justify-between gap-3">
                <div>
                  <h2 className="font-semibold text-navy-900">{application.studentName} · {application.studentNumber}</h2>
                  <p className="mt-1 text-sm text-slate-500">{application.preferredBlockName || 'No block preference'} · {new Date(application.submittedAt).toLocaleString()}</p>
                </div>
                <span className="text-sm font-semibold">{application.status}</span>
              </div>
              <p className="mt-3 text-sm text-slate-700">{application.reason}</p>
              {application.reviewNote ? <p className="mt-2 text-sm text-slate-500">Review: {application.reviewNote}</p> : null}
              {application.status === 'PENDING' ? (
                <div className="mt-4 grid gap-3 sm:grid-cols-[1fr_auto_auto] sm:items-end">
                  <FormField label="Review note">
                    <input className={inputClass} maxLength={1000} value={reviewNotes[application.id] || ''} onChange={(event) => setReviewNotes((current) => ({ ...current, [application.id]: event.target.value }))} />
                  </FormField>
                  <button type="button" disabled={savingId === application.id} onClick={() => review(application, 'APPROVED')} className="rounded-lg bg-emerald-700 px-4 py-2.5 text-sm font-semibold text-white disabled:opacity-50">
                    Approve
                  </button>
                  <button type="button" disabled={savingId === application.id} onClick={() => review(application, 'REJECTED')} className="rounded-lg border border-red-200 px-4 py-2.5 text-sm font-semibold text-red-700 disabled:opacity-50">
                    Reject
                  </button>
                </div>
              ) : null}
            </article>
          ))}
        </div>
      ) : null}
    </div>
  )
}
