import { Bell } from 'lucide-react'
import PageHeader from '../../components/common/PageHeader'
import EmptyState from '../../components/common/EmptyState'
import { useAppData } from '../../context/AppDataContext'
import { useAuth } from '../../context/AuthContext'
import { notificationService } from '../../services/notificationService'
import { formatDateTime } from '../../utils/formatters'

export default function NotificationsPage() {
  const { notifications } = useAppData()
  const { user } = useAuth()
  const items = notifications.filter((item) => {
    if (!item.role.includes(user.role)) return false
    if (user.role === 'STUDENT' && item.studentId && item.studentId !== user.studentId) return false
    return true
  })

  return (
    <div>
      <PageHeader
        title="Notifications"
        description="Mock operational alerts for this preview. A real notification feed can be connected later."
        actions={
          <button type="button" className="rounded-lg border px-3 py-2 text-sm" onClick={() => notificationService.markAllRead()}>
            Mark all read
          </button>
        }
      />
      {items.length === 0 ? (
        <div className="rounded-xl border border-slate-200 bg-white shadow-card">
          <EmptyState icon={Bell} title="No notifications" description="There are no alerts for this role yet." />
        </div>
      ) : (
        <div className="space-y-3">
          {items.map((item) => (
            <button
              type="button"
              key={item.id}
              onClick={() => notificationService.markRead(item.id)}
              className={`w-full rounded-xl border px-5 py-4 text-left shadow-card ${item.read ? 'border-slate-200 bg-white' : 'border-brand-100 bg-brand-50'}`}
            >
              <div className="flex items-start justify-between gap-3">
                <div>
                  <p className="text-sm font-semibold text-navy-900">{item.title}</p>
                  <p className="mt-1 text-sm text-slate-600">{item.message}</p>
                </div>
                <span className="text-xs text-slate-400">{formatDateTime(item.time)}</span>
              </div>
            </button>
          ))}
        </div>
      )}
    </div>
  )
}
