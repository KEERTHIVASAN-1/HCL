import { useMemo, useState } from 'react'
import { DoorOpen } from 'lucide-react'
import PageHeader from '../../components/common/PageHeader'
import SearchBar from '../../components/common/SearchBar'
import DataTable from '../../components/tables/DataTable'
import StatusBadge from '../../components/common/StatusBadge'
import OccupancyBar from '../../components/common/OccupancyBar'
import { useAppData } from '../../context/AppDataContext'
import { usePagination } from '../../hooks/usePagination'
import { formatCurrency, formatDate } from '../../utils/formatters'

export default function AllocationsPage() {
  const { allocations, rooms, studentMap, applications } = useAppData()
  const [query, setQuery] = useState('')
  const filtered = useMemo(
    () =>
      allocations.filter((item) => {
        const student = studentMap[item.studentId]
        return `${item.id} ${item.studentId} ${item.roomId} ${student?.name || ''}`.toLowerCase().includes(query.toLowerCase())
      }),
    [allocations, query, studentMap],
  )
  const pager = usePagination(filtered)
  const waiting = applications.filter((item) => item.status === 'Waitlisted')
  const availableRooms = rooms.filter((room) => room.status !== 'Maintenance' && room.occupied < room.capacity)

  return (
    <div>
      <PageHeader title="Room allocations" description="Active assignments, remaining capacity and students currently on the waiting list." />
      <div className="mb-4 grid gap-4 lg:grid-cols-2">
        <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-card">
          <h2 className="text-sm font-semibold text-navy-900">Available rooms</h2>
          <div className="mt-3 space-y-3">
            {availableRooms.map((room) => (
              <div key={room.id} className="flex items-center justify-between rounded-lg bg-slate-50 px-3 py-2">
                <div>
                  <p className="text-sm font-medium text-navy-900">{room.roomNumber} · {room.roomType}</p>
                  <p className="text-xs text-slate-500">Block {room.block} · {formatCurrency(room.monthlyFee)} / month</p>
                </div>
                <OccupancyBar occupied={room.occupied} capacity={room.capacity} />
              </div>
            ))}
          </div>
        </section>
        <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-card">
          <h2 className="text-sm font-semibold text-navy-900">Waiting list</h2>
          <div className="mt-3 space-y-3">
            {waiting.length ? waiting.map((item) => (
              <div key={item.id} className="rounded-lg bg-orange-50 px-3 py-2">
                <p className="text-sm font-medium text-navy-900">{studentMap[item.studentId]?.name} · {item.preferredRoomType}</p>
                <p className="text-xs text-slate-600">{item.remarks}</p>
              </div>
            )) : <p className="text-sm text-slate-500">No students on the waiting list.</p>}
          </div>
        </section>
      </div>
      <div className="mb-4 rounded-xl border border-slate-200 bg-white p-4 shadow-card">
        <SearchBar value={query} onChange={setQuery} placeholder="Search allocations" />
      </div>
      <DataTable
        emptyIcon={DoorOpen}
        columns={[
          { key: 'id', header: 'Allocation ID' },
          { key: 'studentId', header: 'Student', render: (row) => studentMap[row.studentId]?.name || row.studentId },
          { key: 'roomId', header: 'Room' },
          { key: 'allocatedOn', header: 'Allocated on', render: (row) => formatDate(row.allocatedOn) },
          { key: 'allocatedBy', header: 'Allocated by' },
          { key: 'status', header: 'Status', render: (row) => <StatusBadge value={row.status} /> },
        ]}
        rows={pager.pageItems}
        page={pager.page}
        totalPages={pager.totalPages}
        total={pager.total}
        onPageChange={pager.setPage}
      />
    </div>
  )
}
