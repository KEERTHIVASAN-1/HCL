import { useCallback, useEffect, useState } from 'react'
import { Bar, BarChart, CartesianGrid, Legend, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import { Building2, Users, Wallet } from 'lucide-react'
import PageHeader from '../../components/common/PageHeader'
import ChartCard from '../../components/charts/ChartCard'
import StatCard from '../../components/common/StatCard'
import EmptyState from '../../components/common/EmptyState'
import ErrorState from '../../components/common/ErrorState'
import LoadingState from '../../components/common/LoadingState'
import { useAppData } from '../../context/AppDataContext'
import { dashboardService } from '../../services/dashboardService'

export default function ReportsPage() {
  const { resources, refresh } = useAppData()
  const [summary, setSummary] = useState(null)
  const [occupancyByBlock, setOccupancyByBlock] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [requestVersion, setRequestVersion] = useState(0)

  const loadReports = useCallback(async () => {
    setLoading(true)
    setError('')
    try {
      const [currentSummary, occupancy] = await Promise.all([
        dashboardService.getSummary(),
        dashboardService.getOccupancyByBlock(),
      ])
      if (!Array.isArray(occupancy)) throw new Error('The backend returned an invalid occupancy report.')
      setSummary(currentSummary)
      setOccupancyByBlock(occupancy)
    } catch (requestError) {
      setError(requestError.message)
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    loadReports()
  }, [loadReports, requestVersion])

  const resourceError = resources.students.error || resources.rooms.error || resources.hostelBlocks.error
  const resourceLoading = resources.students.loading || resources.rooms.loading || resources.hostelBlocks.loading
  const retry = () => {
    refresh.all()
    setRequestVersion((value) => value + 1)
  }

  if (resourceError || error) return <ErrorState message={resourceError || error} onRetry={retry} />
  if (resourceLoading || loading) return <LoadingState label="Loading report data…" />
  if (!summary?.students && !summary?.rooms && !summary?.hostelBlocks) {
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
        <StatCard label="Students" value={summary.students} icon={Users} />
        <StatCard label="Rooms" value={summary.rooms} icon={Building2} tone="green" />
        <StatCard label="Pending applications" value={summary.pendingApplications} icon={Users} tone="blue" />
        <StatCard label="Open complaints" value={summary.openComplaints} icon={Building2} tone="orange" />
        <StatCard label="Outstanding fees" value={Number(summary.outstandingFees).toFixed(2)} icon={Wallet} tone="orange" />
      </div>
      <div className="mt-6 grid gap-4 xl:grid-cols-2">
        <ChartCard title="Occupancy by block" description="Occupied beds versus capacity calculated from persisted room and student records.">
          {occupancyByBlock.length ? (
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={occupancyByBlock}>
                <CartesianGrid strokeDasharray="3 3" stroke="#E8E1D2" />
                <XAxis dataKey="block" />
                <YAxis />
                <Tooltip />
                <Legend />
                <Bar dataKey="occupied" name="Occupied" fill="#D4AF37" radius={[6, 6, 0, 0]} />
                <Bar dataKey="capacity" name="Capacity" fill="#D0C9BB" radius={[6, 6, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          ) : (
            <EmptyState title="No room occupancy data" description="Occupancy by block will appear after blocks and rooms are created." />
          )}
        </ChartCard>
        <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-card">
          <h2 className="text-sm font-semibold text-navy-900">Other reports</h2>
          <p className="mt-2 text-sm text-slate-600">
            Historical trends are not reported because the system does not store event or allocation history. Values above reflect the current database state.
          </p>
        </section>
      </div>
    </div>
  )
}
