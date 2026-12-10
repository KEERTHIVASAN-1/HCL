import { useMemo } from 'react'
import {
  Bar,
  BarChart,
  CartesianGrid,
  Legend,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts'
import PageHeader from '../../components/common/PageHeader'
import ChartCard from '../../components/charts/ChartCard'
import StatCard from '../../components/common/StatCard'
import { useAppData } from '../../context/AppDataContext'
import { occupancyTrend } from '../../data/mockData'
import { formatCurrency } from '../../utils/formatters'
import { Building2, Receipt, Users } from 'lucide-react'

export default function ReportsPage() {
  const { students, rooms, fees, applications } = useAppData()
  const occupancyByBlock = useMemo(() => {
    const groups = {}
    rooms.forEach((room) => {
      if (!groups[room.block]) groups[room.block] = { block: `Block ${room.block}`, occupied: 0, capacity: 0 }
      groups[room.block].occupied += room.occupied
      groups[room.block].capacity += room.capacity
    })
    return Object.values(groups)
  }, [rooms])

  const collected = fees.filter((item) => item.status === 'Paid').reduce((sum, item) => sum + item.amount, 0)

  return (
    <div>
      <PageHeader title="Reports" description="Operational snapshot for occupancy, applications and hostel collections. Charts use sample plus live mock-store values." />
      <div className="grid gap-4 sm:grid-cols-3">
        <StatCard label="Active residents" value={students.filter((item) => item.accountStatus === 'Active').length} icon={Users} />
        <StatCard label="Rooms in service" value={rooms.filter((item) => item.status !== 'Maintenance').length} icon={Building2} tone="green" />
        <StatCard label="Collected this ledger" value={formatCurrency(collected)} icon={Receipt} tone="navy" />
      </div>
      <div className="mt-6 grid gap-4 xl:grid-cols-2">
        <ChartCard title="Occupancy by block" description="Filled beds versus total capacity.">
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
        </ChartCard>
        <ChartCard title="Term occupancy trend" description="Campus-wide occupancy percentage.">
          <ResponsiveContainer width="100%" height="100%">
            <BarChart data={occupancyTrend}>
              <CartesianGrid strokeDasharray="3 3" stroke="#E2E8F0" />
              <XAxis dataKey="month" />
              <YAxis unit="%" />
              <Tooltip />
              <Legend />
              <Bar dataKey="occupancy" name="Occupancy %" fill="#163056" radius={[6, 6, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </ChartCard>
      </div>
      <section className="mt-4 rounded-xl border border-slate-200 bg-white p-5 shadow-card">
        <h2 className="text-sm font-semibold text-navy-900">Application pipeline</h2>
        <p className="mt-2 text-sm text-slate-600">
          {applications.filter((item) => item.status === 'Pending').length} pending, {applications.filter((item) => item.status === 'Waitlisted').length} waitlisted, {applications.filter((item) => item.status === 'Approved').length} approved.
        </p>
      </section>
    </div>
  )
}
