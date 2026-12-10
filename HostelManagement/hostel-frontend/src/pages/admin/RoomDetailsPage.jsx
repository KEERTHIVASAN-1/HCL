import { Link, useNavigate, useParams } from 'react-router-dom'
import PageHeader from '../../components/common/PageHeader'
import StatusBadge from '../../components/common/StatusBadge'
import EmptyState from '../../components/common/EmptyState'
import OccupancyBar from '../../components/common/OccupancyBar'
import { useAppData } from '../../context/AppDataContext'
import { formatCurrency } from '../../utils/formatters'

export default function RoomDetailsPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const { roomMap, students, allocations } = useAppData()
  const room = roomMap[id]

  if (!room) {
    return <EmptyState title="Room not found" description="This room is not in the demo store." action={<button type="button" className="text-sm font-medium text-brand-700" onClick={() => navigate('/rooms')}>Back to rooms</button>} />
  }

  const occupants = students.filter((item) => item.roomId === room.id)
  const history = allocations.filter((item) => item.roomId === room.id)

  return (
    <div>
      <PageHeader title={`Room ${room.roomNumber}`} description={`Block ${room.block} · Floor ${room.floor} · ${room.roomType}`} actions={<Link to="/rooms" className="rounded-lg border px-3 py-2 text-sm">Back</Link>} />
      <div className="grid gap-4 lg:grid-cols-3">
        <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-card lg:col-span-2">
          <div className="flex flex-wrap items-center justify-between gap-3">
            <StatusBadge value={room.status} />
            <OccupancyBar occupied={room.occupied} capacity={room.capacity} />
          </div>
          <dl className="mt-5 grid gap-4 sm:grid-cols-2 text-sm">
            <div><p className="text-xs uppercase text-slate-400">Capacity</p><p>{room.capacity}</p></div>
            <div><p className="text-xs uppercase text-slate-400">Occupied beds</p><p>{room.occupied}</p></div>
            <div><p className="text-xs uppercase text-slate-400">Available beds</p><p>{room.capacity - room.occupied}</p></div>
            <div><p className="text-xs uppercase text-slate-400">Monthly fee</p><p>{formatCurrency(room.monthlyFee)}</p></div>
            <div><p className="text-xs uppercase text-slate-400">Gender wing</p><p>{room.gender}</p></div>
            <div><p className="text-xs uppercase text-slate-400">Amenities</p><p>{room.amenities?.join(', ')}</p></div>
          </dl>
        </section>
        <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-card">
          <h2 className="text-sm font-semibold text-navy-900">Current occupants</h2>
          <div className="mt-3 space-y-2">
            {occupants.length ? occupants.map((item) => (
              <Link key={item.id} to={`/students/${item.id}`} className="block rounded-lg bg-slate-50 px-3 py-2 text-sm hover:bg-slate-100">
                {item.name} · {item.id}
              </Link>
            )) : <p className="text-sm text-slate-500">No occupants assigned.</p>}
          </div>
        </section>
      </div>
      <section className="mt-4 rounded-xl border border-slate-200 bg-white p-5 shadow-card">
        <h2 className="text-sm font-semibold text-navy-900">Allocation history</h2>
        <div className="mt-3 space-y-2 text-sm">
          {history.map((item) => (
            <p key={item.id} className="rounded-lg bg-slate-50 px-3 py-2">{item.studentId} · {item.status} · {item.allocatedOn}</p>
          ))}
        </div>
      </section>
    </div>
  )
}
