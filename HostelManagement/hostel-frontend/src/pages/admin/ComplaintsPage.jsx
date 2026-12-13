import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import PageHeader from '../../components/common/PageHeader'
import EmptyState from '../../components/common/EmptyState'
import ErrorState from '../../components/common/ErrorState'
import LoadingState from '../../components/common/LoadingState'
import { inputClass } from '../../components/forms/FormField'
import { complaintService } from '../../services/complaintService'

const statuses = ['SUBMITTED', 'IN_PROGRESS', 'RESOLVED', 'CLOSED']

export default function ComplaintsPage() {
  const [complaints, setComplaints] = useState([])
  const [selectedStatuses, setSelectedStatuses] = useState({})
  const [loading, setLoading] = useState(true)
  const [savingId, setSavingId] = useState(null)
  const [error, setError] = useState('')
  const [actionError, setActionError] = useState('')
  const [message, setMessage] = useState('')
  const [requestVersion, setRequestVersion] = useState(0)

  const loadComplaints = useCallback(async () => {
    try {
      const records = await complaintService.getAll()
      if (!Array.isArray(records)) throw new Error('The backend returned an invalid complaint response.')
      setComplaints(records)
      setSelectedStatuses(Object.fromEntries(records.map((item) => [item.id, item.status])))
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

  const updateStatus = async (complaint) => {
    setSavingId(complaint.id)
    setActionError('')
    setMessage('')
    try {
      await complaintService.updateStatus(complaint.id, selectedStatuses[complaint.id])
      setMessage(`Complaint ${complaint.id} status updated.`)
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
      <PageHeader title="Complaints" description="Review student complaints and update their current status." />
      {actionError ? <div className="mb-4"><ErrorState message={actionError} /></div> : null}
      {message ? <p className="mb-4 rounded-lg bg-emerald-50 px-3 py-2 text-sm text-emerald-800">{message}</p> : null}
      {error ? <ErrorState message={error} onRetry={retry} /> : null}
      {loading ? <LoadingState label="Loading complaints…" /> : null}
      {!loading && !error && !complaints.length ? (
        <section className="rounded-xl border border-slate-200 bg-white shadow-card">
          <EmptyState title="No complaints submitted yet" description="Student complaints will appear here when submitted." />
        </section>
      ) : null}
      {!loading && !error && complaints.length ? (
        <div className="space-y-3">
          {complaints.map((complaint) => (
            <article key={complaint.id} className="rounded-xl border border-slate-200 bg-white p-4 shadow-card">
              <div className="flex flex-wrap items-start justify-between gap-3">
                <div>
                  <Link to={`/complaints/${complaint.id}`} className="font-semibold text-brand-700">{complaint.subject}</Link>
                  <p className="mt-1 text-sm text-slate-500">{complaint.studentName} · {complaint.studentNumber}</p>
                </div>
                <p className="text-xs text-slate-400">{new Date(complaint.createdAt).toLocaleString()}</p>
              </div>
              <p className="mt-3 text-sm text-slate-700">{complaint.description}</p>
              <div className="mt-4 flex flex-wrap items-end gap-3">
                <label className="block">
                  <span className="mb-1.5 block text-sm font-medium text-slate-700">Status</span>
                  <select className={inputClass} value={selectedStatuses[complaint.id] || complaint.status} onChange={(event) => setSelectedStatuses((current) => ({ ...current, [complaint.id]: event.target.value }))}>
                    {statuses.map((status) => <option key={status} value={status}>{status.replaceAll('_', ' ')}</option>)}
                  </select>
                </label>
                <button type="button" disabled={savingId === complaint.id} onClick={() => updateStatus(complaint)} className="rounded-lg border border-slate-200 px-4 py-2.5 text-sm font-semibold text-navy-900 disabled:opacity-50">
                  {savingId === complaint.id ? 'Saving…' : 'Save status'}
                </button>
              </div>
            </article>
          ))}
        </div>
      ) : null}
    </div>
  )
}
