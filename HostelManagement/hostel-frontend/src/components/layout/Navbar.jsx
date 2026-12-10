import { useMemo, useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { LogOut, Menu, Search, UserRound } from 'lucide-react'
import { useAuth } from '../../context/AuthContext'
import { initials } from '../../utils/formatters'
import NotificationDropdown from '../common/NotificationDropdown'

const titles = {
  '/dashboard': 'Dashboard',
  '/students': 'Student management',
  '/rooms': 'Room management',
  '/applications': 'Accommodation applications',
  '/allocations': 'Room allocations',
  '/smart-allocation': 'Smart allocation',
  '/complaints': 'Complaint management',
  '/fees': 'Fee management',
  '/reports': 'Reports',
  '/settings': 'Settings',
  '/notifications': 'Notifications',
  '/my-room': 'My room',
  '/apply': 'Accommodation application',
  '/my-complaints': 'My complaints',
  '/my-fees': 'My fees',
  '/profile': 'Profile',
}

export default function Navbar({ onMenu }) {
  const { user, logout, isDemo } = useAuth()
  const location = useLocation()
  const navigate = useNavigate()
  const [menuOpen, setMenuOpen] = useState(false)
  const [query, setQuery] = useState('')

  const crumb = useMemo(() => {
    const match = Object.keys(titles).find((path) => location.pathname.startsWith(path) && path !== '/')
    if (location.pathname.startsWith('/students/')) return 'Student details'
    if (location.pathname.startsWith('/rooms/')) return 'Room details'
    if (location.pathname.startsWith('/complaints/')) return 'Complaint details'
    return titles[match] || 'HostelHub'
  }, [location.pathname])

  const submitSearch = (event) => {
    event.preventDefault()
    const value = query.trim().toLowerCase()
    if (!value) return
    if (user.role === 'STUDENT') navigate('/my-complaints')
    else if (value.includes('room')) navigate('/rooms')
    else if (value.includes('fee')) navigate('/fees')
    else if (value.includes('complaint')) navigate('/complaints')
    else navigate('/students')
  }

  return (
    <header className="sticky top-0 z-20 border-b border-slate-200 bg-white/95 backdrop-blur">
      {isDemo ? (
        <div className="bg-navy-900 px-4 py-1.5 text-center text-[11px] text-slate-200">
          Frontend preview with mock data. Demo login is not real authentication. Spring Boot JWT will replace this later.
        </div>
      ) : null}
      <div className="flex items-center gap-3 px-4 py-3 lg:px-6">
        <button type="button" onClick={onMenu} className="rounded-lg border border-slate-200 p-2 text-slate-600 lg:hidden">
          <Menu className="h-4 w-4" />
        </button>
        <div className="min-w-0 flex-1">
          <p className="text-[11px] uppercase tracking-wide text-slate-400">HostelHub / {user.role}</p>
          <h1 className="truncate text-sm font-semibold text-navy-900">{crumb}</h1>
        </div>
        <form onSubmit={submitSearch} className="hidden min-w-[240px] max-w-md flex-1 md:block">
          <label className="relative block">
            <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
            <input
              value={query}
              onChange={(event) => setQuery(event.target.value)}
              placeholder="Search students, rooms, complaints"
              className="w-full rounded-lg border border-slate-200 bg-slate-50 py-2 pl-9 pr-3 text-sm outline-none focus:border-brand-500 focus:bg-white"
            />
          </label>
        </form>
        <NotificationDropdown />
        <div className="relative">
          <button
            type="button"
            onClick={() => setMenuOpen((value) => !value)}
            className="flex items-center gap-2 rounded-lg border border-slate-200 px-2 py-1.5"
          >
            <span className="flex h-8 w-8 items-center justify-center rounded-full bg-navy-900 text-xs font-semibold text-white">
              {initials(user.name)}
            </span>
            <span className="hidden text-left text-sm md:block">
              <span className="block font-medium text-navy-900">{user.name}</span>
              <span className="block text-xs text-slate-500">{user.title}</span>
            </span>
          </button>
          {menuOpen ? (
            <div className="absolute right-0 mt-2 w-48 overflow-hidden rounded-xl border border-slate-200 bg-white shadow-panel">
              <Link to="/settings" onClick={() => setMenuOpen(false)} className="flex items-center gap-2 px-4 py-2.5 text-sm hover:bg-slate-50">
                <UserRound className="h-4 w-4" /> Account
              </Link>
              <button
                type="button"
                onClick={() => {
                  setMenuOpen(false)
                  logout()
                  navigate('/login')
                }}
                className="flex w-full items-center gap-2 px-4 py-2.5 text-sm text-red-600 hover:bg-red-50"
              >
                <LogOut className="h-4 w-4" /> Logout
              </button>
            </div>
          ) : null}
        </div>
      </div>
    </header>
  )
}
