import { useCallback, useEffect, useMemo, useState } from 'react'
import { Link } from 'react-router-dom'
import { BedDouble, Building2, Users } from 'lucide-react'
import { Cell, Legend, Pie, PieChart, ResponsiveContainer, Tooltip } from 'recharts'
import PageHeader from '../../components/common/PageHeader'
import StatCard from '../../components/common/StatCard'
import ChartCard from '../../components/charts/ChartCard'
import EmptyState from '../../components/common/EmptyState'
import ErrorState from '../../components/common/ErrorState'
import LoadingState from '../../components/common/LoadingState'
import { useAppData } from '../../context/AppDataContext'
import { dashboardService } from '../../services/dashboardService'

const pieColors = ['#2563EB', '#0F766E', '#D97706', '#BE123C']

export default function AdminDashboard() {
  const { students, rooms, hostelBlocks, resources, refresh } = useAppData()
  const [summary, setSummary] = useState(null)
  const [summaryLoading, setSummaryLoading] = useState(true)
  const [summaryError, setSummaryError] = useState('')
  const [requestVersion, setRequestVersion] = useState(0)
  const roomDistribution = useMemo(() => {
    const groups = {}
    rooms.forEach((room) => {
      groups[room.roomType] = (groups[room.roomType] || 0) + Number(room.occupied || 0)
    })
    return Object.entries(groups).map(([name, value]) => ({ name, value }))
  }, [rooms])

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

  if (error) {
    return <ErrorState message={error} onRetry={retry} />
  }
  if (loading) return <LoadingState label="Loading student and room records…" />
  if (!summary?.students && !summary?.rooms && !hostelBlocks.length) {
    return (
      <div className="rounded-xl border border-slate-200 bg-white shadow-card">
        <EmptyState title="No dashboard data yet" description="Create hostel blocks, rooms and student records to populate this overview." />
      </div>
    )
  }

  return (
    <div>
      <PageHeader
        title="Administration overview"
        description="Live student and room information retrieved from the Spring Boot API."
        actions={
          <>
            <Link to="/students" className="rounded-lg bg-brand-600 px-3 py-2 text-sm font-semibold text-white">Add student</Link>
            <Link to="/smart-allocation" className="rounded-lg border border-slate-200 bg-white px-3 py-2 text-sm font-semibold">Assign a room</Link>
          </>
        }
      />
      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <StatCard label="Total students" value={summary.students} icon={Users} tone="navy" />
        <StatCard label="Total rooms" value={summary.rooms} icon={Building2} tone="blue" />
        <StatCard label="Occupied beds" value={summary.occupiedBeds} icon={BedDouble} tone="green" />
        <StatCard label="Available beds" value={summary.availableBeds} icon={BedDouble} tone="blue" />
      </div>

      <div className="mt-6 grid gap-4 xl:grid-cols-2">
        <ChartCard title="Room occupancy distribution" description="Occupied beds by room type, from current room records.">
          {roomDistribution.length ? (
            <ResponsiveContainer width="100%" height="100%">
              <PieChart>
                <Pie data={roomDistribution} dataKey="value" nameKey="name" innerRadius={50} outerRadius={80} label>
                  {roomDistribution.map((entry, index) => (
                    <Cell key={entry.name} fill={pieColors[index % pieColors.length]} />
                  ))}
                </Pie>
                <Tooltip />
                <Legend />
              </PieChart>
            </ResponsiveContainer>
          ) : (
            <EmptyState title="No room records available" description="Room occupancy will appear here after rooms are created." />
          )}
        </ChartCard>
        <ListCard title="Student records" to="/students" rows={students.slice(0, 5)} render={(item) => `${item.name} · ${item.department || 'Department not provided'}`} />
        <ListCard title="Room records" to="/rooms" rows={rooms.slice(0, 5)} render={(item) => `${item.roomNumber} · Block ${item.block}`} />
      </div>
    </div>
  )
}

function ListCard({ title, to, rows, render }) {
  return (
    <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-card">
      <div className="mb-3 flex items-center justify-between">
        <h2 className="text-sm font-semibold text-navy-900">{title}</h2>
        <Link to={to} className="text-xs font-medium text-brand-700">View all</Link>
      </div>
      <div className="space-y-3">
        {rows.length ? rows.map((row) => (
          <div key={row.id} className="rounded-lg bg-slate-50 px-3 py-2.5">
            <p className="text-sm font-medium text-navy-900">{render(row)}</p>
          </div>
        )) : <p className="text-sm text-slate-500">No records available.</p>}
      </div>
    </section>
  )
}
