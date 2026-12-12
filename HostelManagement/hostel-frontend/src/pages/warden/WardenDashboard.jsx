import { Link } from 'react-router-dom'
import { BedDouble, Building2, Users } from 'lucide-react'
import PageHeader from '../../components/common/PageHeader'
import StatCard from '../../components/common/StatCard'
import ErrorState from '../../components/common/ErrorState'
import LoadingState from '../../components/common/LoadingState'
import EmptyState from '../../components/common/EmptyState'
import { useAppData } from '../../context/AppDataContext'

export default function WardenDashboard() {
  const { students, rooms, resources, refresh } = useAppData()
  const error = resources.students.error || resources.rooms.error
  const loading = resources.students.loading || resources.rooms.loading

  if (error) return <ErrorState message={error} onRetry={() => refresh.all()} />
  if (loading) return <LoadingState label="Loading student and room records…" />
  if (!students.length && !rooms.length) {
    return (
      <div className="rounded-xl border border-slate-200 bg-white shadow-card">
        <EmptyState title="No dashboard data yet" description="Live student and room records will appear here after they are created." />
      </div>
    )
  }

  const occupied = rooms.reduce((sum, room) => sum + Number(room.occupied || 0), 0)
  const capacity = rooms.reduce((sum, room) => sum + Number(room.capacity || 0), 0)
  const availableRooms = rooms.filter((room) => Number(room.availableSeats || 0) > 0).length

  return (
    <div>
      <PageHeader
        title="Warden operations"
        description="Live resident and room information from the backend. Applications, complaints and activity feeds are not yet available."
        actions={
          <>
            <Link to="/students" className="rounded-lg bg-brand-600 px-3 py-2 text-sm font-semibold text-white">View students</Link>
            <Link to="/rooms" className="rounded-lg border bg-white px-3 py-2 text-sm font-semibold">View rooms</Link>
          </>
        }
      />
      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <StatCard label="Total students" value={students.length} icon={Users} tone="navy" />
        <StatCard label="Room occupancy" value={`${occupied}/${capacity}`} icon={BedDouble} tone="blue" />
        <StatCard label="Total rooms" value={rooms.length} icon={Building2} tone="orange" />
        <StatCard label="Rooms with available beds" value={availableRooms} icon={Building2} tone="green" />
      </div>
    </div>
  )
}
