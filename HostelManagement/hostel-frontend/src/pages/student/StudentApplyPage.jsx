import { useCallback, useEffect, useState } from 'react'
import PageHeader from '../../components/common/PageHeader'
import EmptyState from '../../components/common/EmptyState'
import ErrorState from '../../components/common/ErrorState'
import LoadingState from '../../components/common/LoadingState'
import FormField, { inputClass } from '../../components/forms/FormField'
import { useAppData } from '../../context/AppDataContext'
import { applicationService } from '../../services/applicationService'

export default function StudentApplyPage() {
  const { hostelBlocks, resources, refresh } = useAppData()
  const [applications, setApplications] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [saving, setSaving] = useState(false)
  const [actionError, setActionError] = useState('')
  const [message, setMessage] = useState('')
  const [preferredBlockId, setPreferredBlockId] = useState('')
  const [reason, setReason] = useState('')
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

  const submitApplication = async (event) => {
    event.preventDefault()
    setSaving(true)
    setActionError('')
    setMessage('')
    try {
      await applicationService.create({
        preferredBlockId: preferredBlockId ? Number(preferredBlockId) : null,
        reason,
      })
      setReason('')
      setPreferredBlockId('')
      setMessage('Your application was submitted.')
      setLoading(true)
      setRequestVersion((value) => value + 1)
    } catch (requestError) {
      setActionError(requestError.message)
    } finally {
      setSaving(false)
    }
  }

  return (
    <div>
      <PageHeader title="Apply for accommodation" description="Submit an accommodation request and track its review status." />
      {resources.hostelBlocks.error ? <ErrorState message={resources.hostelBlocks.error} onRetry={refresh.hostelBlocks} /> : null}
      {actionError ? <div className="mb-4"><ErrorState message={actionError} /></div> : null}
      {message ? <p className="mb-4 rounded-lg bg-emerald-50 px-3 py-2 text-sm text-emerald-800">{message}</p> : null}
      <form onSubmit={submitApplication} className="mb-6 max-w-2xl rounded-xl border border-slate-200 bg-white p-5 shadow-card">
        <div className="grid gap-4">
          <FormField label="Preferred hostel block">
            <select className={inputClass} value={preferredBlockId} onChange={(event) => setPreferredBlockId(event.target.value)} disabled={resources.hostelBlocks.loading}>
              <option value="">No preference</option>
              {hostelBlocks.map((block) => <option key={block.id} value={block.id}>{block.name} ({block.code})</option>)}
            </select>
          </FormField>
          <FormField label="Reason for accommodation">
            <textarea className={`${inputClass} min-h-28`} value={reason} onChange={(event) => setReason(event.target.value)} maxLength={1000} required />
          </FormField>
        </div>
        <button type="submit" disabled={saving || resources.hostelBlocks.loading} className="mt-4 rounded-lg bg-brand-600 px-4 py-2 text-sm font-semibold text-white disabled:opacity-60">
          {saving ? 'Submitting…' : 'Submit application'}
        </button>
      </form>

      <h2 className="mb-3 text-sm font-semibold text-navy-900">Your applications</h2>
      {error ? <ErrorState message={error} onRetry={retry} /> : null}
      {loading ? <LoadingState label="Loading your applications…" /> : null}
      {!loading && !error && !applications.length ? (
        <section className="rounded-xl border border-slate-200 bg-white shadow-card">
          <EmptyState title="No applications submitted" description="Your accommodation requests will be listed here." />
        </section>
      ) : null}
      {!loading && !error && applications.length ? (
        <div className="space-y-3">
          {applications.map((application) => (
            <article key={application.id} className="rounded-xl border border-slate-200 bg-white p-4 shadow-card">
              <div className="flex flex-wrap justify-between gap-2">
                <h3 className="font-semibold text-navy-900">{application.preferredBlockName || 'No block preference'}</h3>
                <span className="text-sm font-medium">{application.status.replaceAll('_', ' ')}</span>
              </div>
              <p className="mt-2 text-sm text-slate-600">{application.reason}</p>
              {application.reviewNote ? <p className="mt-2 text-sm text-slate-500">Review: {application.reviewNote}</p> : null}
              <p className="mt-2 text-xs text-slate-400">Submitted {new Date(application.submittedAt).toLocaleString()}</p>
            </article>
          ))}
        </div>
      ) : null}
    </div>
  )
}
