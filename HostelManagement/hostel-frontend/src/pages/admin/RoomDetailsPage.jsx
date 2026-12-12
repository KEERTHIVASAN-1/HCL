import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import PageHeader from '../../components/common/PageHeader'
import EmptyState from '../../components/common/EmptyState'
import ErrorState from '../../components/common/ErrorState'
import LoadingState from '../../components/common/LoadingState'
import OccupancyBar from '../../components/common/OccupancyBar'
import { roomService } from '../../services/roomService'

export default function RoomDetailsPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const [room, setRoom] = useState(null)
  const [students, setStudents] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [loadedId, setLoadedId] = useState(null)
  const [requestVersion, setRequestVersion] = useState(0)

  useEffect(() => {
    let active = true
    Promise.all([roomService.getById(id), roomService.getStudents(id)])
      .then(([roomRecord, roomStudents]) => {
        if (active) {
          setRoom(roomRecord)
          setStudents(roomStudents)
          setLoadedId(id)
          setError('')
        }
      })
      .catch((requestError) => {
        if (active) {
          setLoadedId(id)
          setError(requestError.message)
        }
      })
      .finally(() => {
        if (active) setLoading(false)
      })
    return () => {
      active = false
    }
  }, [id, requestVersion])

  const currentError = loadedId === id ? error : ''
  const currentLoading = loading || loadedId !== id
  const retryRoom = () => {
    setLoading(true)
    setError('')
    setLoadedId(null)
    setRequestVersion((current) => current + 1)
  }

  if (currentError) return <ErrorState message={currentError} onRetry={retryRoom} />
  if (currentLoading) return <LoadingState label="Loading room and student records…" />
  if (!room) {
    return (
      <EmptyState
        title="Room not found"
        description="The backend did not return a room with this ID."
        action={<button type="button" className="text-sm font-medium text-brand-700" onClick={() => navigate('/rooms')}>Back to rooms</button>}
      />
    )
  }

  return (
    <div>
      <PageHeader
        title={`Room ${room.roomNumber}`}
        description={`Block ${room.block} · Floor ${room.floor} · ${room.roomType}`}
        actions={<Link to="/rooms" className="rounded-lg border px-3 py-2 text-sm">Back</Link>}
      />
      <div className="grid gap-4 lg:grid-cols-3">
        <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-card lg:col-span-2">
          <div className="flex flex-wrap items-center justify-between gap-3">
            <p className="text-sm text-slate-600">Room occupancy</p>
            <OccupancyBar occupied={room.occupied} capacity={room.capacity} />
          </div>
          <dl className="mt-5 grid gap-4 sm:grid-cols-2 text-sm">
            <div><p className="text-xs uppercase text-slate-400">Capacity</p><p>{room.capacity}</p></div>
            <div><p className="text-xs uppercase text-slate-400">Occupied beds</p><p>{room.occupied}</p></div>
            <div><p className="text-xs uppercase text-slate-400">Available beds</p><p>{room.availableSeats}</p></div>
            <div><p className="text-xs uppercase text-slate-400">Room type</p><p>{room.roomType}</p></div>
          </dl>
        </section>
        <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-card">
          <h2 className="text-sm font-semibold text-navy-900">Current occupants</h2>
          <div className="mt-3 space-y-2">
            {students.length ? students.map((student) => (
              <Link key={student.id} to={`/students/${student.id}`} className="block rounded-lg bg-slate-50 px-3 py-2 text-sm hover:bg-slate-100">
                {student.name} · {student.studentNumber}
              </Link>
            )) : <p className="text-sm text-slate-500">No students are assigned to this room.</p>}
          </div>
        </section>
      </div>
    </div>
  )
}
