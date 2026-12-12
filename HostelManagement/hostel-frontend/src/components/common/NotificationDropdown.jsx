import { useState } from 'react'
import { Bell } from 'lucide-react'
import { Link } from 'react-router-dom'

export default function NotificationDropdown() {
  const [open, setOpen] = useState(false)

  return (
    <div className="relative">
      <button
        type="button"
        onClick={() => setOpen((value) => !value)}
        aria-label="Notifications"
        className="relative rounded-lg border border-slate-200 bg-white p-2 text-slate-600 hover:bg-slate-50"
      >
        <Bell className="h-4 w-4" />
      </button>
      {open ? (
        <div className="absolute right-0 z-40 mt-2 w-80 overflow-hidden rounded-xl border border-slate-200 bg-white shadow-panel">
          <div className="border-b border-slate-100 px-4 py-3">
            <p className="text-sm font-semibold text-navy-900">Notifications</p>
          </div>
          <p className="px-4 py-4 text-sm text-slate-500">
            Notifications are unavailable until the backend API is implemented.
          </p>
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
