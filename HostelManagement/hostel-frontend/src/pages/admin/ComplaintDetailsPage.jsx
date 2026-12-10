import { useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import PageHeader from '../../components/common/PageHeader'
import StatusBadge from '../../components/common/StatusBadge'
import EmptyState from '../../components/common/EmptyState'
import FormField, { inputClass } from '../../components/forms/FormField'
import { useAppData } from '../../context/AppDataContext'
import { complaintService } from '../../services/complaintService'
import { COMPLAINT_STATUSES } from '../../utils/constants'
import { formatDate } from '../../utils/formatters'

export default function ComplaintDetailsPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const { complaints, studentMap } = useAppData()
  const complaint = complaints.find((item) => item.id === id)
  const [status, setStatus] = useState(complaint?.status || 'Submitted')
  const [notes, setNotes] = useState(complaint?.resolutionNotes || '')
  const [saving, setSaving] = useState(false)
  const [saved, setSaved] = useState('')

  if (!complaint) {
    return <EmptyState title="Complaint not found" description="This ticket is not in the demo store." action={<button type="button" className="text-sm font-medium text-brand-700" onClick={() => navigate('/complaints')}>Back</button>} />
  }

  const student = studentMap[complaint.studentId]

  return (
    <div>
      <PageHeader title={complaint.id} description={`${complaint.category} · ${student?.name || complaint.studentId}`} actions={<Link to="/complaints" className="rounded-lg border px-3 py-2 text-sm">Back</Link>} />
      <div className="grid gap-4 lg:grid-cols-3">
        <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-card lg:col-span-2">
          <div className="flex gap-2">
            <StatusBadge value={complaint.status} />
            <StatusBadge value={complaint.priority} />
          </div>
          <p className="mt-4 text-sm leading-6 text-slate-700">{complaint.description}</p>
          <dl className="mt-5 grid gap-3 text-sm sm:grid-cols-2">
            <div><p className="text-xs uppercase text-slate-400">Submitted</p><p>{formatDate(complaint.submittedOn)}</p></div>
            <div><p className="text-xs uppercase text-slate-400">Assigned warden</p><p>{complaint.assignedWarden}</p></div>
          </dl>
        </section>
        <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-card">
          <h2 className="text-sm font-semibold text-navy-900">Update status</h2>
          <div className="mt-4 space-y-4">
            <FormField label="Status">
              <select className={inputClass} value={status} onChange={(event) => setStatus(event.target.value)}>
                {COMPLAINT_STATUSES.map((item) => <option key={item}>{item}</option>)}
              </select>
            </FormField>
            <FormField label="Resolution notes">
              <textarea className={`${inputClass} min-h-28`} value={notes} onChange={(event) => setNotes(event.target.value)} />
            </FormField>
            {saved ? <p className="text-sm text-emerald-700">{saved}</p> : null}
            <button
              type="button"
              disabled={saving}
              className="w-full rounded-lg bg-brand-600 py-2 text-sm font-semibold text-white"
              onClick={async () => {
                setSaving(true)
                await complaintService.update(complaint.id, { status, resolutionNotes: notes })
                setSaving(false)
                setSaved('Complaint updated in mock state.')
              }}
            >
              {saving ? 'Saving…' : 'Save update'}
            </button>
          </div>
        </section>
      </div>
    </div>
  )
}
