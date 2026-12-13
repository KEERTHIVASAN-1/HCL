import { useCallback, useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import PageHeader from '../../components/common/PageHeader'
import ErrorState from '../../components/common/ErrorState'
import LoadingState from '../../components/common/LoadingState'
import { inputClass } from '../../components/forms/FormField'
import { complaintService } from '../../services/complaintService'

const statuses = ['IN_PROGRESS', 'RESOLVED', 'CLOSED']

export default function ComplaintDetailsPage() {
  const { id } = useParams()
  const [complaint, setComplaint] = useState(null)
  const [status, setStatus] = useState('')
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')
  const [requestVersion, setRequestVersion] = useState(0)

  const loadComplaint = useCallback(async () => {
    setLoading(true)
    setError('')
    try {
      const record = await complaintService.getById(id)
      setComplaint(record)
      setStatus(record.status)
    } catch (requestError) {
      setError(requestError.message)
    } finally {
      setLoading(false)
    }
  }, [id])

  useEffect(() => {
    loadComplaint()
  }, [loadComplaint, requestVersion])

  const saveStatus = async () => {
    setSaving(true)
    setError('')
    setMessage('')
    try {
      const updated = await complaintService.updateStatus(id, status)
      setComplaint(updated)
      setStatus(updated.status)
      setMessage('Complaint status updated.')
    } catch (requestError) {
      setError(requestError.message)
    } finally {
      setSaving(false)
    }
  }

  return (
    <div>
      <PageHeader title={complaint?.subject || 'Complaint details'} description="Complaint details and current resolution status from the backend." actions={<Link to="/complaints" className="rounded-lg border border-slate-200 px-3 py-2 text-sm">Back to complaints</Link>} />
      {error ? <ErrorState message={error} onRetry={() => setRequestVersion((value) => value + 1)} /> : null}
      {loading ? <LoadingState label="Loading complaint…" /> : null}
      {!loading && !error && complaint ? (
        <section className="max-w-3xl rounded-xl border border-slate-200 bg-white p-5 shadow-card">
          <p className="text-sm text-slate-500">{complaint.studentName} · {complaint.studentNumber}</p>
          <p className="mt-4 whitespace-pre-wrap text-sm text-slate-700">{complaint.description}</p>
          <p className="mt-3 text-xs text-slate-400">Submitted {new Date(complaint.createdAt).toLocaleString()}</p>
          <div className="mt-5 flex flex-wrap items-end gap-3">
            <label className="block">
              <span className="mb-1.5 block text-sm font-medium text-slate-700">Status</span>
              <select className={inputClass} value={status} onChange={(event) => setStatus(event.target.value)}>
                {complaint.status === 'SUBMITTED' ? <option value="SUBMITTED">SUBMITTED</option> : null}
                {statuses.map((item) => <option key={item} value={item}>{item.replaceAll('_', ' ')}</option>)}
              </select>
            </label>
            <button type="button" disabled={saving || status === complaint.status} onClick={saveStatus} className="rounded-lg bg-brand-600 px-4 py-2.5 text-sm font-semibold text-white disabled:opacity-50">
              {saving ? 'Saving…' : 'Update status'}
            </button>
          </div>
          {message ? <p className="mt-3 text-sm text-emerald-700">{message}</p> : null}
        </section>
      ) : null}
    </div>
  )
}
