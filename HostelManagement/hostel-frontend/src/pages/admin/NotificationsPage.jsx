import { useCallback, useEffect, useState } from 'react'
import PageHeader from '../../components/common/PageHeader'
import EmptyState from '../../components/common/EmptyState'
import ErrorState from '../../components/common/ErrorState'
import LoadingState from '../../components/common/LoadingState'
import { notificationService } from '../../services/notificationService'

export default function NotificationsPage() {
  const [notifications, setNotifications] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [requestVersion, setRequestVersion] = useState(0)

  const loadNotifications = useCallback(async () => {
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

  const retry = () => {
    setLoading(true)
    setError('')
    setRequestVersion((value) => value + 1)
  }

  useEffect(() => {
    loadNotifications()
  }, [loadNotifications, requestVersion])

  const markRead = async (id) => {
    try {
      const updated = await notificationService.markRead(id)
      setNotifications((current) => current.map((item) => item.id === id ? updated : item))
    } catch (requestError) {
      setError(requestError.message)
    }
  }

  return (
    <div>
      <PageHeader title="Notifications" description="Notifications generated from real HostelHub account activity." />
      {error ? <ErrorState message={error} onRetry={retry} /> : null}
      {loading ? <LoadingState label="Loading notifications…" /> : null}
      {!loading && !error && !notifications.length ? (
        <section className="rounded-xl border border-slate-200 bg-white shadow-card">
          <EmptyState title="No notifications" description="New account activity will appear here when the backend records it." />
        </section>
      ) : null}
      {!loading && !error && notifications.length ? (
        <div className="space-y-3">
          {notifications.map((notification) => (
            <article key={notification.id} className={`rounded-xl border bg-white p-4 shadow-card ${notification.readAt ? 'border-slate-200' : 'border-brand-200'}`}>
              <div className="flex flex-wrap items-start justify-between gap-3">
                <div>
                  <h2 className="font-semibold text-navy-900">{notification.title}</h2>
                  <p className="mt-1 text-sm text-slate-600">{notification.message}</p>
                  <p className="mt-2 text-xs text-slate-400">{new Date(notification.createdAt).toLocaleString()}</p>
                </div>
                {!notification.readAt ? (
                  <button type="button" onClick={() => markRead(notification.id)} className="text-sm font-medium text-brand-700">Mark as read</button>
                ) : <span className="text-xs text-slate-400">Read</span>}
              </div>
            </article>
          ))}
        </div>
      ) : null}
    </div>
  )
}
