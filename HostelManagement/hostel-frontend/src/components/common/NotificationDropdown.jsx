import { useMemo, useState } from 'react'
import { Bell } from 'lucide-react'
import { Link } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import { useAppData } from '../../context/AppDataContext'
import { notificationService } from '../../services/notificationService'
import { formatDateTime } from '../../utils/formatters'

export default function NotificationDropdown() {
  const { user } = useAuth()
  const { notifications } = useAppData()
  const [open, setOpen] = useState(false)

  const items = useMemo(
    () =>
      notifications.filter((item) => {
        if (!item.role.includes(user.role)) return false
        if (user.role === 'STUDENT' && item.studentId && item.studentId !== user.studentId) return false
        return true
      }),
    [notifications, user],
  )
  const unread = items.filter((item) => !item.read).length

  return (
    <div className="relative">
      <button
        type="button"
        onClick={() => setOpen((value) => !value)}
        className="relative rounded-lg border border-slate-200 bg-white p-2 text-slate-600 hover:bg-slate-50"
      >
        <Bell className="h-4 w-4" />
        {unread > 0 ? (
          <span className="absolute -right-1 -top-1 min-w-[18px] rounded-full bg-red-600 px-1 text-center text-[10px] font-semibold text-white">
            {unread}
          </span>
        ) : null}
      </button>
      {open ? (
        <div className="absolute right-0 z-40 mt-2 w-80 overflow-hidden rounded-xl border border-slate-200 bg-white shadow-panel">
          <div className="flex items-center justify-between border-b border-slate-100 px-4 py-3">
            <p className="text-sm font-semibold text-navy-900">Notifications</p>
            <button
              type="button"
              className="text-xs font-medium text-brand-600"
              onClick={() => notificationService.markAllRead()}
            >
              Mark all read
            </button>
          </div>
          <div className="max-h-80 overflow-y-auto">
            {items.slice(0, 6).map((item) => (
              <button
                type="button"
                key={item.id}
                onClick={() => notificationService.markRead(item.id)}
                className={`block w-full border-b border-slate-50 px-4 py-3 text-left ${item.read ? 'bg-white' : 'bg-brand-50/40'}`}
              >
                <p className="text-sm font-medium text-navy-900">{item.title}</p>
                <p className="mt-1 text-xs text-slate-500">{item.message}</p>
                <p className="mt-1 text-[11px] text-slate-400">{formatDateTime(item.time)}</p>
              </button>
            ))}
          </div>
          <Link
            to="/notifications"
            onClick={() => setOpen(false)}
            className="block px-4 py-3 text-center text-sm font-medium text-brand-700 hover:bg-slate-50"
          >
            View all notifications
          </Link>
        </div>
      ) : null}
    </div>
  )
}
