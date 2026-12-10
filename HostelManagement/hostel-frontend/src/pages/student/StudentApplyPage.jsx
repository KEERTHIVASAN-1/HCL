import { useState } from 'react'
import PageHeader from '../../components/common/PageHeader'
import StatusBadge from '../../components/common/StatusBadge'
import FormField, { inputClass } from '../../components/forms/FormField'
import { useAuth } from '../../context/AuthContext'
import { useAppData } from '../../context/AppDataContext'
import { allocationService } from '../../services/allocationService'
import { BLOCKS, ROOM_TYPES } from '../../utils/constants'
import { formatDate } from '../../utils/formatters'

export default function StudentApplyPage() {
  const { user } = useAuth()
  const { applications } = useAppData()
  const studentId = user.studentId
  const mine = applications.filter((item) => item.studentId === studentId)
  const [preferredRoomType, setPreferredRoomType] = useState('Double')
  const [preferredBlock, setPreferredBlock] = useState('A')
  const [remarks, setRemarks] = useState('')
  const [saving, setSaving] = useState(false)
  const [message, setMessage] = useState('')

  return (
    <div>
      <PageHeader title="Apply for accommodation" description="Submit a room preference. Allocation decisions are completed by the warden or admin." />
      <div className="grid gap-4 lg:grid-cols-2">
        <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-card">
          <h2 className="text-sm font-semibold text-navy-900">New application</h2>
          <div className="mt-4 space-y-4">
            <FormField label="Preferred room type">
              <select className={inputClass} value={preferredRoomType} onChange={(event) => setPreferredRoomType(event.target.value)}>
                {ROOM_TYPES.map((item) => <option key={item}>{item}</option>)}
              </select>
            </FormField>
            <FormField label="Preferred block">
              <select className={inputClass} value={preferredBlock} onChange={(event) => setPreferredBlock(event.target.value)}>
                {BLOCKS.map((item) => <option key={item}>{item}</option>)}
              </select>
            </FormField>
            <FormField label="Notes">
              <textarea className={`${inputClass} min-h-24`} value={remarks} onChange={(event) => setRemarks(event.target.value)} />
            </FormField>
            {message ? <p className="text-sm text-emerald-700">{message}</p> : null}
            <button
              type="button"
              disabled={saving}
              className="rounded-lg bg-brand-600 px-4 py-2 text-sm font-semibold text-white"
              onClick={async () => {
                setSaving(true)
                await allocationService.createApplication({ studentId, preferredRoomType, preferredBlock, remarks })
                setSaving(false)
                setMessage('Application submitted in the demo workspace.')
                setRemarks('')
              }}
            >
              {saving ? 'Submitting…' : 'Submit application'}
            </button>
          </div>
        </section>
        <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-card">
          <h2 className="text-sm font-semibold text-navy-900">Your applications</h2>
          <div className="mt-3 space-y-2">
            {mine.length ? mine.map((item) => (
              <div key={item.id} className="rounded-lg bg-slate-50 px-3 py-3 text-sm">
                <div className="flex items-center justify-between">
                  <span className="font-medium text-navy-900">{item.id}</span>
                  <StatusBadge value={item.status} />
                </div>
                <p className="mt-1 text-slate-600">{item.preferredRoomType} · Block {item.preferredBlock} · {formatDate(item.submittedOn)}</p>
                <p className="mt-1 text-xs text-slate-500">{item.remarks}</p>
              </div>
            )) : <p className="text-sm text-slate-500">No applications yet.</p>}
          </div>
        </section>
      </div>
    </div>
  )
}
