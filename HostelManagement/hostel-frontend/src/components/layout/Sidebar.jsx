import { NavLink } from 'react-router-dom'
import { Building2, X } from 'lucide-react'
import { navForRole } from './navConfig'
import { useAuth } from '../../context/AuthContext'

export default function Sidebar({ open, onClose }) {
  const { user } = useAuth()
  const items = navForRole(user.role)

  return (
    <>
      {open ? (
        <button
          type="button"
          aria-label="Close menu"
          className="fixed inset-0 z-30 bg-slate-900/40 lg:hidden"
          onClick={onClose}
        />
      ) : null}
      <aside
        className={`fixed inset-y-0 left-0 z-40 flex w-72 flex-col bg-navy-950 text-slate-200 transition-transform duration-200 lg:static lg:translate-x-0 ${
          open ? 'translate-x-0' : '-translate-x-full'
        }`}
      >
        <div className="flex items-center justify-between px-5 py-5">
          <div className="flex items-center gap-3">
            <span className="rounded-xl bg-brand-600 p-2 text-white">
              <Building2 className="h-5 w-5" />
            </span>
            <div>
              <p className="text-sm font-semibold text-white">HostelHub</p>
              <p className="text-xs text-slate-400">Hostel administration</p>
            </div>
          </div>
          <button type="button" className="rounded-lg p-1 text-slate-400 lg:hidden" onClick={onClose}>
            <X className="h-5 w-5" />
          </button>
        </div>

        <nav className="flex-1 space-y-1 overflow-y-auto px-3 pb-6 scrollbar-thin">
          {items.map((item) => {
            const Icon = item.icon
            return (
              <NavLink
                key={item.to}
                to={item.to}
                onClick={onClose}
                className={({ isActive }) =>
                  `flex items-center gap-3 rounded-lg px-3 py-2.5 text-sm transition ${
                    isActive ? 'bg-navy-800 text-white' : 'text-slate-300 hover:bg-navy-900 hover:text-white'
                  }`
                }
              >
                <Icon className="h-4 w-4" />
                {item.label}
              </NavLink>
            )
          })}
        </nav>
        <div className="border-t border-white/10 px-4 py-4 text-xs text-slate-400">
          Signed in as {user.role.toLowerCase()}
        </div>
      </aside>
    </>
  )
}
