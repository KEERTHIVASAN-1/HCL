import { useCallback, useEffect, useState } from 'react'
import PageHeader from '../../components/common/PageHeader'
import EmptyState from '../../components/common/EmptyState'
import ErrorState from '../../components/common/ErrorState'
import LoadingState from '../../components/common/LoadingState'
import FormField, { inputClass } from '../../components/forms/FormField'
import { complaintService } from '../../services/complaintService'

export default function StudentComplaintsPage() {
  const [complaints, setComplaints] = useState([])
  const [subject, setSubject] = useState('')
  const [description, setDescription] = useState('')
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')
  const [actionError, setActionError] = useState('')
  const [message, setMessage] = useState('')
  const [requestVersion, setRequestVersion] = useState(0)

  const loadComplaints = useCallback(async () => {
    try {
      const records = await complaintService.getAll()
      if (!Array.isArray(records)) throw new Error('The backend returned an invalid complaint response.')
      setComplaints(records)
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
    loadComplaints()
  }, [loadComplaints, requestVersion])

  const submitComplaint = async (event) => {
    event.preventDefault()
    setSaving(true)
    setActionError('')
    setMessage('')
    try {
      await complaintService.create({ subject, description })
      setSubject('')
      setDescription('')
      setMessage('Your complaint was submitted.')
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
      <PageHeader title="My complaints" description="Submit a hostel complaint and track its current status." />
      {actionError ? <div className="mb-4"><ErrorState message={actionError} /></div> : null}
      {message ? <p className="mb-4 rounded-lg bg-emerald-50 px-3 py-2 text-sm text-emerald-800">{message}</p> : null}
      <form onSubmit={submitComplaint} className="mb-6 max-w-2xl rounded-xl border border-slate-200 bg-white p-5 shadow-card">
        <div className="grid gap-4">
          <FormField label="Subject">
            <input className={inputClass} value={subject} onChange={(event) => setSubject(event.target.value)} maxLength={120} required />
          </FormField>
          <FormField label="Description">
            <textarea className={`${inputClass} min-h-28`} value={description} onChange={(event) => setDescription(event.target.value)} maxLength={2000} required />
          </FormField>
        </div>
        <button type="submit" disabled={saving} className="mt-4 rounded-lg bg-brand-600 px-4 py-2 text-sm font-semibold text-white disabled:opacity-60">
          {saving ? 'Submitting…' : 'Submit complaint'}
        </button>
      </form>

      <h2 className="mb-3 text-sm font-semibold text-navy-900">Your complaints</h2>
      {error ? <ErrorState message={error} onRetry={retry} /> : null}
      {loading ? <LoadingState label="Loading your complaints…" /> : null}
      {!loading && !error && !complaints.length ? (
        <section className="rounded-xl border border-slate-200 bg-white shadow-card">
          <EmptyState title="No complaints submitted yet" description="Your submitted complaints will appear here." />
        </section>
      ) : null}
      {!loading && !error && complaints.length ? (
        <div className="space-y-3">
          {complaints.map((complaint) => (
            <article key={complaint.id} className="rounded-xl border border-slate-200 bg-white p-4 shadow-card">
              <div className="flex flex-wrap justify-between gap-2">
                <h3 className="font-semibold text-navy-900">{complaint.subject}</h3>
                <span className="text-sm font-medium">{complaint.status.replaceAll('_', ' ')}</span>
              </div>
              <p className="mt-2 text-sm text-slate-600">{complaint.description}</p>
              <p className="mt-2 text-xs text-slate-400">Submitted {new Date(complaint.createdAt).toLocaleString()}</p>
            </article>
          ))}
        </div>
      ) : null}
    </div>
  )
}
