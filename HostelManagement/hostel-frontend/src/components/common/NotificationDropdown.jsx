import { useCallback, useEffect, useState } from 'react'
import { Bell } from 'lucide-react'
import { Link } from 'react-router-dom'
import ErrorState from './ErrorState'
import LoadingState from './LoadingState'
import { notificationService } from '../../services/notificationService'

export default function NotificationDropdown() {
  const [open, setOpen] = useState(false)
  const [notifications, setNotifications] = useState([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [requestVersion, setRequestVersion] = useState(0)

  const loadNotifications = useCallback(async () => {
    setLoading(true)
    setError('')
    try {
      const records = await notificationService.getAll()
      if (!Array.isArray(records)) throw new Error('The backend returned an invalid notification response.')
      setNotifications(records)
    } catch (requestError) {
      setError(requestError.message)
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    if (open) loadNotifications()
  }, [open, loadNotifications, requestVersion])

  const markRead = async (id) => {
    try {
      const updated = await notificationService.markRead(id)
      setNotifications((current) => current.map((item) => item.id === id ? updated : item))
    } catch (requestError) {
      setError(requestError.message)
    }
  }

  return (
    <div className="relative">
      <button
        type="button"
        onClick={() => setOpen((value) => !value)}
        aria-label="Notifications"
        className="relative rounded-lg border border-slate-200 bg-white p-2 text-slate-600 hover:bg-slate-50"
      >
        <Bell className="h-4 w-4" />
        {notifications.some((item) => !item.readAt) ? <span className="absolute -right-1 -top-1 h-2 w-2 rounded-full bg-red-500" /> : null}
      </button>
      {open ? (
        <div className="absolute right-0 z-40 mt-2 w-80 overflow-hidden rounded-xl border border-slate-200 bg-white shadow-panel">
          <div className="border-b border-slate-100 px-4 py-3">
            <p className="text-sm font-semibold text-navy-900">Notifications</p>
          </div>
          {error ? <div className="p-3"><ErrorState message={error} onRetry={() => setRequestVersion((value) => value + 1)} /></div> : null}
          {loading ? <LoadingState label="Loading notifications…" /> : null}
          {!loading && !error && !notifications.length ? <p className="px-4 py-4 text-sm text-slate-500">No notifications.</p> : null}
          {!loading && !error ? notifications.slice(0, 5).map((notification) => (
            <div key={notification.id} className="border-b border-slate-100 px-4 py-3">
              <p className="text-sm font-medium text-navy-900">{notification.title}</p>
              <p className="mt-1 text-xs text-slate-600">{notification.message}</p>
              {!notification.readAt ? <button type="button" onClick={() => markRead(notification.id)} className="mt-2 text-xs font-medium text-brand-700">Mark as read</button> : null}
            </div>
          )) : null}
          <Link
            to="/notifications"
            onClick={() => setOpen(false)}
            className="block px-4 py-3 text-center text-sm font-medium text-brand-700 hover:bg-slate-50"
          >
            View notifications
          </Link>
        </div>
      ) : null}
    </div>
  )
}
