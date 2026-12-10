import { useState } from 'react'
import PageHeader from '../../components/common/PageHeader'
import StatusBadge from '../../components/common/StatusBadge'
import FormField, { inputClass } from '../../components/forms/FormField'
import { useAuth } from '../../context/AuthContext'
import { useAppData } from '../../context/AppDataContext'
import { complaintService } from '../../services/complaintService'
import { COMPLAINT_CATEGORIES, COMPLAINT_PRIORITIES } from '../../utils/constants'
import { hasErrors, validateComplaint } from '../../utils/validators'
import { formatDate } from '../../utils/formatters'

export default function StudentComplaintsPage() {
  const { user } = useAuth()
  const { complaints } = useAppData()
  const mine = complaints.filter((item) => item.studentId === user.studentId)
  const [form, setForm] = useState({ category: 'Maintenance', description: '', priority: 'Medium' })
  const [errors, setErrors] = useState({})
  const [saving, setSaving] = useState(false)
  const [message, setMessage] = useState('')

  return (
    <div>
      <PageHeader title="My complaints" description="Submit hostel issues and track resolution status." />
      <div className="grid gap-4 lg:grid-cols-2">
        <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-card">
          <h2 className="text-sm font-semibold text-navy-900">Submit a complaint</h2>
          <div className="mt-4 space-y-4">
            <FormField label="Category" error={errors.category}>
              <select className={inputClass} value={form.category} onChange={(event) => setForm({ ...form, category: event.target.value })}>
                {COMPLAINT_CATEGORIES.map((item) => <option key={item}>{item}</option>)}
              </select>
            </FormField>
            <FormField label="Priority" error={errors.priority}>
              <select className={inputClass} value={form.priority} onChange={(event) => setForm({ ...form, priority: event.target.value })}>
                {COMPLAINT_PRIORITIES.map((item) => <option key={item}>{item}</option>)}
              </select>
            </FormField>
            <FormField label="Description" error={errors.description}>
              <textarea className={`${inputClass} min-h-28`} value={form.description} onChange={(event) => setForm({ ...form, description: event.target.value })} />
            </FormField>
            {message ? <p className="text-sm text-emerald-700">{message}</p> : null}
            <button
              type="button"
              disabled={saving}
              className="rounded-lg bg-brand-600 px-4 py-2 text-sm font-semibold text-white"
              onClick={async () => {
                const nextErrors = validateComplaint(form)
                setErrors(nextErrors)
                if (hasErrors(nextErrors)) return
                setSaving(true)
                await complaintService.create({ ...form, studentId: user.studentId })
                setSaving(false)
                setMessage('Complaint submitted.')
                setForm({ ...form, description: '' })
              }}
            >
              {saving ? 'Submitting…' : 'Submit complaint'}
            </button>
          </div>
        </section>
        <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-card">
          <h2 className="text-sm font-semibold text-navy-900">Your tickets</h2>
          <div className="mt-3 space-y-2">
            {mine.map((item) => (
              <div key={item.id} className="rounded-lg bg-slate-50 px-3 py-3 text-sm">
                <div className="flex items-center justify-between">
                  <span className="font-medium">{item.id} · {item.category}</span>
                  <StatusBadge value={item.status} />
                </div>
                <p className="mt-1 text-slate-600">{item.description}</p>
                <p className="mt-1 text-xs text-slate-400">{formatDate(item.submittedOn)}</p>
              </div>
            ))}
          </div>
        </section>
      </div>
    </div>
  )
}
