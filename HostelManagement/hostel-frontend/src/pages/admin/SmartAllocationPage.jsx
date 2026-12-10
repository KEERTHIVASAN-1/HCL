import { useMemo, useState } from 'react'
import { Sparkles } from 'lucide-react'
import PageHeader from '../../components/common/PageHeader'
import StatusBadge from '../../components/common/StatusBadge'
import EmptyState from '../../components/common/EmptyState'
import ConfirmationDialog from '../../components/common/ConfirmationDialog'
import OccupancyBar from '../../components/common/OccupancyBar'
import { useAppData } from '../../context/AppDataContext'
import { useAuth } from '../../context/AuthContext'
import { allocationService, suggestRooms } from '../../services/allocationService'
import { formatCurrency, formatDate } from '../../utils/formatters'

export default function SmartAllocationPage() {
  const { applications, rooms, students, studentMap } = useAppData()
  const { user } = useAuth()
  const [pending, setPending] = useState(null)
  const [saving, setSaving] = useState(false)

  const cards = useMemo(() => {
    return applications
      .filter((item) => ['Pending', 'Waitlisted'].includes(item.status))
      .map((application) => {
        const student = studentMap[application.studentId]
        const suggestions = suggestRooms(application, rooms, students)
        return { application, student, suggestion: suggestions[0], alternatives: suggestions.slice(1, 3) }
      })
  }, [applications, rooms, students, studentMap])

  return (
    <div>
      <PageHeader
        title="Smart Allocation"
        description="Rule-based suggestions for awaiting students. This is not AI. Matching preferred type, block and remaining capacity will later run in the Java backend."
      />
      {cards.length === 0 ? (
        <div className="rounded-xl border border-slate-200 bg-white shadow-card">
          <EmptyState icon={Sparkles} title="No students awaiting allocation" description="All current applications are already approved or rejected." />
        </div>
      ) : (
        <div className="grid gap-4 xl:grid-cols-2">
          {cards.map(({ application, student, suggestion, alternatives }) => (
            <article key={application.id} className="rounded-xl border border-slate-200 bg-white p-5 shadow-card">
              <div className="flex items-start justify-between gap-3">
                <div>
                  <p className="text-sm font-semibold text-navy-900">{student?.name}</p>
                  <p className="text-xs text-slate-500">{application.studentId} · Applied {formatDate(application.submittedOn)}</p>
                </div>
                <StatusBadge value={application.status} />
              </div>
              <p className="mt-3 text-sm text-slate-600">Prefers {application.preferredRoomType} in Block {application.preferredBlock}.</p>
              {suggestion ? (
                <div className="mt-4 rounded-lg border border-brand-100 bg-brand-50 p-4">
                  <p className="text-xs font-semibold uppercase tracking-wide text-brand-700">Suggested allocation</p>
                  <div className="mt-2 flex items-center justify-between gap-3">
                    <div>
                      <p className="font-semibold text-navy-900">{suggestion.room.roomNumber}</p>
                      <p className="text-xs text-slate-600">{suggestion.room.roomType} · {formatCurrency(suggestion.room.monthlyFee)} / month</p>
                    </div>
                    <OccupancyBar occupied={suggestion.room.occupied} capacity={suggestion.room.capacity} />
                  </div>
                  <p className="mt-3 text-sm text-slate-700">{suggestion.reason}</p>
                  <button
                    type="button"
                    className="mt-4 rounded-lg bg-brand-600 px-3 py-2 text-sm font-semibold text-white"
                    onClick={() => setPending({ application, room: suggestion.room })}
                  >
                    Approve suggested allocation
                  </button>
                </div>
              ) : (
                <p className="mt-4 rounded-lg bg-orange-50 px-3 py-2 text-sm text-orange-800">No suitable room currently available. Keep the student on the waiting list.</p>
              )}
              {alternatives.length ? (
                <div className="mt-4">
                  <p className="text-xs font-semibold uppercase text-slate-400">Other suitable rooms</p>
                  <div className="mt-2 space-y-2">
                    {alternatives.map((item) => (
                      <div key={item.room.id} className="flex items-center justify-between rounded-lg bg-slate-50 px-3 py-2 text-sm">
                        <span>{item.room.roomNumber} · {item.room.roomType}</span>
                        <span className="text-xs text-slate-500">{item.room.capacity - item.room.occupied} beds left</span>
                      </div>
                    ))}
                  </div>
                </div>
              ) : null}
            </article>
          ))}
        </div>
      )}

      <ConfirmationDialog
        open={Boolean(pending)}
        title="Approve suggested allocation"
        message={pending ? `Allocate ${pending.application.studentId} to ${pending.room.roomNumber}? Actual transactional rules will be implemented in Spring Boot.` : ''}
        confirmLabel="Approve allocation"
        tone="primary"
        loading={saving}
        onClose={() => setPending(null)}
        onConfirm={async () => {
          setSaving(true)
          try {
            await allocationService.allocate({
              applicationId: pending.application.id,
              studentId: pending.application.studentId,
              roomId: pending.room.id,
              allocatedBy: user.name,
              notes: 'Approved from Smart Allocation preview.',
            })
            setPending(null)
          } finally {
            setSaving(false)
          }
        }}
      />
    </div>
  )
}
