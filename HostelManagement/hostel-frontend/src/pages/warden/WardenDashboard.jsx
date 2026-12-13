import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { BedDouble, Building2, Users } from 'lucide-react'
import PageHeader from '../../components/common/PageHeader'
import StatCard from '../../components/common/StatCard'
import ErrorState from '../../components/common/ErrorState'
import LoadingState from '../../components/common/LoadingState'
import EmptyState from '../../components/common/EmptyState'
import { useAppData } from '../../context/AppDataContext'
import { dashboardService } from '../../services/dashboardService'

export default function WardenDashboard() {
  const { rooms, resources, refresh } = useAppData()
  const [summary, setSummary] = useState(null)
  const [summaryLoading, setSummaryLoading] = useState(true)
  const [summaryError, setSummaryError] = useState('')
  const [requestVersion, setRequestVersion] = useState(0)

  const loadSummary = useCallback(async () => {
    setSummaryLoading(true)
    setSummaryError('')
    try {
      setSummary(await dashboardService.getSummary())
    } catch (error) {
      setSummaryError(error.message)
    } finally {
      setSummaryLoading(false)
    }
  }, [])

  useEffect(() => {
    loadSummary()
  }, [loadSummary, requestVersion])

  const error = resources.students.error || resources.rooms.error || summaryError
  const loading = resources.students.loading || resources.rooms.loading || summaryLoading
  const retry = () => {
    refresh.all()
    setRequestVersion((value) => value + 1)
  }

  if (error) return <ErrorState message={error} onRetry={retry} />
  if (loading) return <LoadingState label="Loading student and room records…" />
  if (!summary?.students && !summary?.rooms) {
    return (
      <div className="rounded-xl border border-slate-200 bg-white shadow-card">
        <EmptyState title="No dashboard data yet" description="Live student and room records will appear here after they are created." />
      </div>
    )
  }

  const availableRooms = rooms.filter((room) => Number(room.availableSeats || 0) > 0).length

  return (
    <div>
      <PageHeader
        title="Warden operations"
        description="Live resident, room, application and complaint totals retrieved from the backend."
        actions={
          <>
            <Link to="/students" className="rounded-lg bg-brand-600 px-3 py-2 text-sm font-semibold text-white">View students</Link>
            <Link to="/rooms" className="rounded-lg border bg-white px-3 py-2 text-sm font-semibold">View rooms</Link>
          </>
        }
      />
      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <StatCard label="Total students" value={summary.students} icon={Users} tone="navy" />
        <StatCard label="Room occupancy" value={`${summary.occupiedBeds}/${summary.totalCapacity}`} icon={BedDouble} tone="blue" />
        <StatCard label="Total rooms" value={summary.rooms} icon={Building2} tone="orange" />
        <StatCard label="Rooms with available beds" value={availableRooms} icon={Building2} tone="green" />
      </div>
    </div>
  )
}
