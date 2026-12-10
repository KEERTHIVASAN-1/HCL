import { useEffect, useMemo, useState } from 'react'
import { Link } from 'react-router-dom'
import {
  BedDouble,
  Building2,
  ClipboardList,
  MessageSquareWarning,
  Receipt,
  Users,
} from 'lucide-react'
import {
  Bar,
  BarChart,
  CartesianGrid,
  Cell,
  Legend,
  Line,
  LineChart,
  Pie,
  PieChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts'
import PageHeader from '../../components/common/PageHeader'
import StatCard from '../../components/common/StatCard'
import ChartCard from '../../components/charts/ChartCard'
import StatusBadge from '../../components/common/StatusBadge'
import ErrorState from '../../components/common/ErrorState'
import { dashboardService } from '../../services/dashboardService'
import { useAppData } from '../../context/AppDataContext'
import { formatCurrency, formatDate } from '../../utils/formatters'

const pieColors = ['#2563EB', '#0F766E', '#D97706', '#BE123C']

export default function AdminDashboard() {
  const { students, rooms, applications, allocations, complaints, fees } = useAppData()
  const [stats, setStats] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    dashboardService
      .getStats()
      .then(setStats)
      .catch((err) => setError(err.message))
  }, [students, rooms, applications, complaints, fees])

  const roomDistribution = useMemo(() => {
    const groups = {}
    rooms.forEach((room) => {
      groups[room.roomType] = (groups[room.roomType] || 0) + room.occupied
    })
    return Object.entries(groups).map(([name, value]) => ({ name, value }))
  }, [rooms])

  if (error) return <ErrorState message={error} onRetry={() => setError('')} />
  if (!stats) return null

  return (
    <div>
      <PageHeader
        title="Administration overview"
        description="Live occupancy, applications, complaints and fee movement from the HostelHub demo workspace."
        actions={
          <>
            <Link to="/students" className="rounded-lg bg-brand-600 px-3 py-2 text-sm font-semibold text-white">
              Add student
            </Link>
            <Link to="/smart-allocation" className="rounded-lg border border-slate-200 bg-white px-3 py-2 text-sm font-semibold">
              Open smart allocation
            </Link>
          </>
        }
      />

      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4 2xl:grid-cols-7">
        <StatCard label="Total students" value={stats.totalStudents} icon={Users} tone="navy" />
        <StatCard label="Total rooms" value={stats.totalRooms} icon={Building2} tone="blue" />
        <StatCard label="Occupied beds" value={stats.occupiedBeds} icon={BedDouble} tone="green" />
        <StatCard label="Available beds" value={stats.availableBeds} icon={BedDouble} tone="blue" />
        <StatCard label="Pending applications" value={stats.pendingApplications} icon={ClipboardList} tone="orange" />
        <StatCard label="Pending complaints" value={stats.pendingComplaints} icon={MessageSquareWarning} tone="red" />
        <StatCard label="Pending fees" value={stats.pendingFees} icon={Receipt} tone="orange" />
      </div>

      <div className="mt-6 grid gap-4 xl:grid-cols-2">
        <ChartCard title="Monthly hostel occupancy" description="Percentage of beds occupied over the current academic term.">
          <ResponsiveContainer width="100%" height="100%">
            <LineChart data={stats.occupancyTrend}>
              <CartesianGrid strokeDasharray="3 3" stroke="#E2E8F0" />
              <XAxis dataKey="month" />
              <YAxis unit="%" />
              <Tooltip />
              <Legend />
              <Line type="monotone" dataKey="occupancy" name="Occupancy %" stroke="#2563EB" strokeWidth={2} />
            </LineChart>
          </ResponsiveContainer>
        </ChartCard>
        <ChartCard title="Room occupancy distribution" description="Occupied beds grouped by room type.">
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
        </ChartCard>
        <ChartCard title="Student application trends" description="Accommodation applications received each month.">
          <ResponsiveContainer width="100%" height="100%">
            <BarChart data={stats.applicationTrend}>
              <CartesianGrid strokeDasharray="3 3" stroke="#E2E8F0" />
              <XAxis dataKey="month" />
              <YAxis />
              <Tooltip />
              <Legend />
              <Bar dataKey="applications" name="Applications" fill="#1E3A5F" radius={[6, 6, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </ChartCard>
        <ChartCard title="Fee collection statistics" description="Collected versus pending hostel fees by month.">
          <ResponsiveContainer width="100%" height="100%">
            <BarChart data={stats.feeCollectionTrend}>
              <CartesianGrid strokeDasharray="3 3" stroke="#E2E8F0" />
              <XAxis dataKey="month" />
              <YAxis />
              <Tooltip formatter={(value) => formatCurrency(value)} />
              <Legend />
              <Bar dataKey="collected" name="Collected" fill="#059669" radius={[6, 6, 0, 0]} />
              <Bar dataKey="pending" name="Pending" fill="#EA580C" radius={[6, 6, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </ChartCard>
      </div>

      <div className="mt-6 grid gap-4 xl:grid-cols-2">
        <ListCard title="Recent student registrations" to="/students" rows={students.slice(0, 5)} render={(item) => `${item.name} · ${item.department} Year ${item.yearOfStudy}`} />
        <ListCard title="Recent room allocations" to="/allocations" rows={allocations.slice(0, 5)} render={(item) => `${item.studentId} → ${item.roomId}`} extra={(item) => formatDate(item.allocatedOn)} />
        <ListCard
          title="Pending applications"
          to="/applications"
          rows={applications.filter((item) => item.status === 'Pending').slice(0, 5)}
          render={(item) => `${item.studentId} · ${item.preferredRoomType}`}
          badge={(item) => item.status}
        />
        <ListCard
          title="Recent complaints"
          to="/complaints"
          rows={complaints.slice(0, 5)}
          render={(item) => `${item.id} · ${item.category}`}
          badge={(item) => item.status}
        />
      </div>
    </div>
  )
}

function ListCard({ title, to, rows, render, extra, badge }) {
  return (
    <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-card">
      <div className="mb-3 flex items-center justify-between">
        <h2 className="text-sm font-semibold text-navy-900">{title}</h2>
        <Link to={to} className="text-xs font-medium text-brand-700">
          View all
        </Link>
      </div>
      <div className="space-y-3">
        {rows.map((row) => (
          <div key={row.id} className="flex items-center justify-between gap-3 rounded-lg bg-slate-50 px-3 py-2.5">
            <div>
              <p className="text-sm font-medium text-navy-900">{render(row)}</p>
              {extra ? <p className="text-xs text-slate-500">{extra(row)}</p> : null}
            </div>
            {badge ? <StatusBadge value={badge(row)} /> : null}
          </div>
        ))}
      </div>
    </section>
  )
}
