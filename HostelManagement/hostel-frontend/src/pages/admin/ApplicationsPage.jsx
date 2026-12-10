import { useMemo, useState } from 'react'
import { ClipboardList } from 'lucide-react'
import PageHeader from '../../components/common/PageHeader'
import SearchBar from '../../components/common/SearchBar'
import FilterPanel from '../../components/common/FilterPanel'
import DataTable from '../../components/tables/DataTable'
import StatusBadge from '../../components/common/StatusBadge'
import ConfirmationDialog from '../../components/common/ConfirmationDialog'
import FormDialog from '../../components/common/FormDialog'
import FormField, { inputClass } from '../../components/forms/FormField'
import { useAppData } from '../../context/AppDataContext'
import { usePagination } from '../../hooks/usePagination'
import { allocationService, suggestRooms } from '../../services/allocationService'
import { formatDate } from '../../utils/formatters'
import { useAuth } from '../../context/AuthContext'

export default function ApplicationsPage() {
  const { applications, students, rooms, studentMap } = useAppData()
  const { user } = useAuth()
  const [query, setQuery] = useState('')
  const [status, setStatus] = useState('all')
  const [selected, setSelected] = useState(null)
  const [roomId, setRoomId] = useState('')
  const [rejectTarget, setRejectTarget] = useState(null)
  const [waitTarget, setWaitTarget] = useState(null)
  const [saving, setSaving] = useState(false)

  const filtered = useMemo(() => {
    return applications.filter((item) => {
      const student = studentMap[item.studentId]
      const haystack = `${item.id} ${item.studentId} ${student?.name || ''}`.toLowerCase()
      return haystack.includes(query.toLowerCase()) && (status === 'all' || item.status === status)
    })
  }, [applications, query, status, studentMap])
  const pager = usePagination(filtered)

  const suggestions = selected ? suggestRooms(selected, rooms, students) : []

  return (
    <div>
      <PageHeader title="Accommodation applications" description="Review student requests, suggest available rooms and send applicants to the waiting list when capacity is tight." />
      <div className="mb-4 flex flex-col gap-3 rounded-xl border border-slate-200 bg-white p-4 shadow-card lg:flex-row lg:items-end">
        <SearchBar value={query} onChange={setQuery} placeholder="Search application or student" />
        <FilterPanel
          filters={[{
            label: 'Status',
            value: status,
            onChange: setStatus,
            options: [
              { value: 'all', label: 'All statuses' },
              { value: 'Pending', label: 'Pending' },
              { value: 'Waitlisted', label: 'Waitlisted' },
              { value: 'Approved', label: 'Approved' },
              { value: 'Rejected', label: 'Rejected' },
            ],
          }]}
        />
      </div>
      <DataTable
        emptyIcon={ClipboardList}
        columns={[
          { key: 'id', header: 'Application' },
          { key: 'submittedOn', header: 'Date', render: (row) => formatDate(row.submittedOn) },
          { key: 'student', header: 'Student', render: (row) => studentMap[row.studentId]?.name || row.studentId },
          { key: 'preferredRoomType', header: 'Preferred type' },
          { key: 'preferredBlock', header: 'Preferred block' },
          { key: 'status', header: 'Status', render: (row) => <StatusBadge value={row.status} /> },
          {
            key: 'actions',
            header: 'Actions',
            render: (row) => (
              <div className="flex gap-2" onClick={(event) => event.stopPropagation()}>
                {['Pending', 'Waitlisted'].includes(row.status) ? (
                  <>
                    <button type="button" className="text-sm font-medium text-brand-700" onClick={() => { setSelected(row); setRoomId('') }}>Allocate</button>
                    <button type="button" className="text-sm font-medium text-orange-700" onClick={() => setWaitTarget(row)}>Waitlist</button>
                    <button type="button" className="text-sm font-medium text-red-600" onClick={() => setRejectTarget(row)}>Reject</button>
                  </>
                ) : <span className="text-xs text-slate-400">No actions</span>}
              </div>
            ),
          },
        ]}
        rows={pager.pageItems}
        page={pager.page}
        totalPages={pager.totalPages}
        total={pager.total}
        onPageChange={pager.setPage}
      />

      <FormDialog
        open={Boolean(selected)}
        title="Confirm room allocation"
        subtitle="Frontend collects the decision. Transactional capacity checks belong in Spring Boot."
        onClose={() => setSelected(null)}
        footer={
          <div className="flex justify-end gap-3">
            <button type="button" className="rounded-lg border px-4 py-2 text-sm" onClick={() => setSelected(null)}>Cancel</button>
            <button
              type="button"
              disabled={!roomId || saving}
              className="rounded-lg bg-brand-600 px-4 py-2 text-sm font-semibold text-white disabled:opacity-50"
              onClick={async () => {
                setSaving(true)
                try {
                  await allocationService.allocate({
                    applicationId: selected.id,
                    studentId: selected.studentId,
                    roomId,
                    allocatedBy: user.name,
                  })
                  setSelected(null)
                } finally {
                  setSaving(false)
                }
              }}
            >
              {saving ? 'Allocating…' : 'Confirm allocation'}
            </button>
          </div>
        }
      >
        {selected ? (
          <div className="space-y-4 text-sm">
            <p>{studentMap[selected.studentId]?.name} requested a {selected.preferredRoomType} room in Block {selected.preferredBlock}.</p>
            <FormField label="Available rooms">
              <select className={inputClass} value={roomId} onChange={(event) => setRoomId(event.target.value)}>
                <option value="">Select a room</option>
                {suggestions.map(({ room, reason }) => (
                  <option key={room.id} value={room.id}>
                    {room.roomNumber} · {room.roomType} · {room.capacity - room.occupied} beds · {reason}
                  </option>
                ))}
              </select>
            </FormField>
            {!suggestions.length ? <p className="text-orange-700">No suitable rooms. Use waitlist.</p> : null}
          </div>
        ) : null}
      </FormDialog>

      <ConfirmationDialog
        open={Boolean(waitTarget)}
        title="Move to waiting list"
        message="Place this applicant on the waiting list because no suitable room is currently available."
        confirmLabel="Waitlist"
        tone="primary"
        onClose={() => setWaitTarget(null)}
        loading={saving}
        onConfirm={async () => {
          setSaving(true)
          await allocationService.waitlist(waitTarget.id)
          setSaving(false)
          setWaitTarget(null)
        }}
      />
      <ConfirmationDialog
        open={Boolean(rejectTarget)}
        title="Reject application"
        message="Reject this accommodation request in the demo workspace."
        confirmLabel="Reject"
        onClose={() => setRejectTarget(null)}
        loading={saving}
        onConfirm={async () => {
          setSaving(true)
          await allocationService.reject(rejectTarget.id, 'Rejected from applications workspace.')
          setSaving(false)
          setRejectTarget(null)
        }}
      />
    </div>
  )
}
