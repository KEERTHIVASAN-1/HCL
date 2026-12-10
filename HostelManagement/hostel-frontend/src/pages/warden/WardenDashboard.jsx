import { Link } from 'react-router-dom'
import { BedDouble, Building2, ClipboardList, MessageSquareWarning, Users } from 'lucide-react'
import PageHeader from '../../components/common/PageHeader'
import StatCard from '../../components/common/StatCard'
import StatusBadge from '../../components/common/StatusBadge'
import { useAppData } from '../../context/AppDataContext'
import { formatDateTime } from '../../utils/formatters'

export default function WardenDashboard() {
  const { students, rooms, applications, complaints, activities } = useAppData()
  const assigned = students.filter((item) => item.allocationStatus === 'Allocated')
  const occupied = rooms.reduce((sum, room) => sum + room.occupied, 0)
  const capacity = rooms.reduce((sum, room) => sum + room.capacity, 0)
  const pendingApps = applications.filter((item) => item.status === 'Pending')
  const pendingComplaints = complaints.filter((item) => ['Submitted', 'In Progress'].includes(item.status))
  const availableRooms = rooms.filter((room) => room.status !== 'Maintenance' && room.occupied < room.capacity)

  return (
    <div>
      <PageHeader
        title="Warden operations"
        description="Focus on assigned residents, room availability, applications and complaints in your blocks."
        actions={
          <>
            <Link to="/applications" className="rounded-lg bg-brand-600 px-3 py-2 text-sm font-semibold text-white">Review applications</Link>
            <Link to="/complaints" className="rounded-lg border bg-white px-3 py-2 text-sm font-semibold">Handle complaints</Link>
          </>
        }
      />
      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-5">
        <StatCard label="Assigned students" value={assigned.length} icon={Users} tone="navy" />
        <StatCard label="Room occupancy" value={`${occupied}/${capacity}`} icon={BedDouble} tone="blue" />
        <StatCard label="Pending applications" value={pendingApps.length} icon={ClipboardList} tone="orange" />
        <StatCard label="Pending complaints" value={pendingComplaints.length} icon={MessageSquareWarning} tone="red" />
        <StatCard label="Available rooms" value={availableRooms.length} icon={Building2} tone="green" />
      </div>
      <div className="mt-6 grid gap-4 xl:grid-cols-2">
        <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-card">
          <div className="mb-3 flex items-center justify-between">
            <h2 className="text-sm font-semibold text-navy-900">Applications to review</h2>
            <Link to="/smart-allocation" className="text-xs font-medium text-brand-700">Smart allocation</Link>
          </div>
          <div className="space-y-2">
            {pendingApps.map((item) => (
              <div key={item.id} className="flex items-center justify-between rounded-lg bg-slate-50 px-3 py-2 text-sm">
                <span>{item.studentId} · {item.preferredRoomType}</span>
                <StatusBadge value={item.status} />
              </div>
            ))}
          </div>
        </section>
        <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-card">
          <h2 className="text-sm font-semibold text-navy-900">Recent activity</h2>
          <div className="mt-3 space-y-2">
            {activities.slice(0, 6).map((item) => (
              <div key={item.id} className="rounded-lg bg-slate-50 px-3 py-2 text-sm">
                <p className="text-navy-900">{item.text}</p>
                <p className="text-xs text-slate-500">{formatDateTime(item.time)}</p>
              </div>
            ))}
          </div>
        </section>
      </div>
    </div>
  )
}
