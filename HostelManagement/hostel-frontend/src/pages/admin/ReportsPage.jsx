import { useMemo } from 'react'
import { Bar, BarChart, CartesianGrid, Legend, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import { Building2, Users } from 'lucide-react'
import PageHeader from '../../components/common/PageHeader'
import ChartCard from '../../components/charts/ChartCard'
import StatCard from '../../components/common/StatCard'
import EmptyState from '../../components/common/EmptyState'
import ErrorState from '../../components/common/ErrorState'
import LoadingState from '../../components/common/LoadingState'
import { useAppData } from '../../context/AppDataContext'

export default function ReportsPage() {
  const { students, rooms, hostelBlocks, resources, refresh } = useAppData()
  const occupancyByBlock = useMemo(() => {
    const groups = new Map(
      hostelBlocks.map((block) => [String(block.id), {
        block: block.name || `Block ${block.code}`,
        occupied: 0,
        capacity: 0,
      }]),
    )
    rooms.forEach((room) => {
      const key = String(room.hostelBlockId)
      const group = groups.get(key)
      if (group) {
        group.occupied += Number(room.occupied || 0)
        group.capacity += Number(room.capacity || 0)
      }
    })
    return [...groups.values()]
  }, [rooms, hostelBlocks])

  const error = resources.students.error || resources.rooms.error || resources.hostelBlocks.error
  const loading = resources.students.loading || resources.rooms.loading || resources.hostelBlocks.loading

  if (error) return <ErrorState message={error} onRetry={() => refresh.all()} />
  if (loading) return <LoadingState label="Loading report data…" />
  if (!students.length && !rooms.length && !hostelBlocks.length) {
    return (
      <div className="rounded-xl border border-slate-200 bg-white shadow-card">
        <EmptyState title="No report data available" description="Create hostel blocks, rooms and student records to populate reports." />
      </div>
    )
  }

  return (
    <div>
      <PageHeader title="Reports" description="Current student, room and occupancy data retrieved from the backend." />
      <div className="grid gap-4 sm:grid-cols-2">
        <StatCard label="Students" value={students.length} icon={Users} />
        <StatCard label="Rooms" value={rooms.length} icon={Building2} tone="green" />
      </div>
      <div className="mt-6 grid gap-4 xl:grid-cols-2">
        <ChartCard title="Occupancy by block" description="Occupied beds versus total capacity in each live hostel block.">
          {occupancyByBlock.length ? (
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={occupancyByBlock}>
                <CartesianGrid strokeDasharray="3 3" stroke="#E2E8F0" />
                <XAxis dataKey="block" />
                <YAxis />
                <Tooltip />
                <Legend />
                <Bar dataKey="occupied" name="Occupied" fill="#2563EB" radius={[6, 6, 0, 0]} />
                <Bar dataKey="capacity" name="Capacity" fill="#94A3B8" radius={[6, 6, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          ) : (
            <EmptyState title="No room occupancy data" description="Occupancy by block will appear after blocks and rooms are created." />
          )}
        </ChartCard>
        <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-card">
          <h2 className="text-sm font-semibold text-navy-900">Other reports</h2>
          <p className="mt-2 text-sm text-slate-600">
            Fee, application and historical trend reports are unavailable until their backend APIs are implemented.
          </p>
        </section>
      </div>
    </div>
  )
}
