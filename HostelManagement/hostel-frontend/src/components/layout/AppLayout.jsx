import { lazy, Suspense, useState } from 'react'
import { Outlet } from 'react-router-dom'
import Sidebar from './Sidebar'
import Navbar from './Navbar'

const GrootAssistant = lazy(() => import('../assistant/GrootAssistant'))

export default function AppLayout() {
  const [open, setOpen] = useState(false)

  return (
    <>
      <div className="min-h-screen bg-slate-50 lg:flex">
        <Sidebar open={open} onClose={() => setOpen(false)} />
        <div className="flex min-h-screen min-w-0 flex-1 flex-col">
          <Navbar onMenu={() => setOpen(true)} />
          <main className="flex-1 px-4 py-6 lg:px-8">
            <Outlet />
          </main>
        </div>
      </div>
      <Suspense fallback={null}>
        <GrootAssistant />
      </Suspense>
    </>
  )
}
