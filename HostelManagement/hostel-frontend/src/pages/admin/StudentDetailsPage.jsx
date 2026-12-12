import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import PageHeader from '../../components/common/PageHeader'
import EmptyState from '../../components/common/EmptyState'
import ErrorState from '../../components/common/ErrorState'
import LoadingState from '../../components/common/LoadingState'
import { useAppData } from '../../context/AppDataContext'
import { studentService } from '../../services/studentService'

export default function StudentDetailsPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const { roomMap, students, resources, refresh } = useAppData()
  const [student, setStudent] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [loadedId, setLoadedId] = useState(null)
  const [requestVersion, setRequestVersion] = useState(0)

  useEffect(() => {
    let active = true
    studentService.getById(id)
      .then((record) => {
        if (active) {
          setStudent(record)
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
  const retryStudent = () => {
    setLoading(true)
    setError('')
    setLoadedId(null)
    setRequestVersion((current) => current + 1)
  }

  if (currentError) return <ErrorState message={currentError} onRetry={retryStudent} />
  if (currentLoading) return <LoadingState label="Loading student record…" />
  if (!student) {
    return (
      <EmptyState
        title="Student not found"
        description="The backend did not return a student with this ID."
        action={<button type="button" onClick={() => navigate('/students')} className="text-sm font-medium text-brand-700">Back to students</button>}
      />
    )
  }
  if (resources.students.error) return <ErrorState message={resources.students.error} onRetry={refresh.students} />
  if (resources.students.loading) return <LoadingState label="Loading student directory…" />
  if (resources.rooms.error) return <ErrorState message={resources.rooms.error} onRetry={refresh.rooms} />
  if (resources.rooms.loading) return <LoadingState label="Loading current room information…" />

  const room = student.roomId ? roomMap[String(student.roomId)] : null
  const roommates = students.filter(
    (item) => String(item.roomId) === String(student.roomId) && String(item.id) !== String(student.id),
  )

  return (
    <div>
      <PageHeader
        title={student.name}
        description={`${student.studentNumber} · ${student.department || 'Department not provided'} · Year ${student.yearOfStudy ?? '—'}`}
        actions={<Link to="/students" className="rounded-lg border px-3 py-2 text-sm">Back</Link>}
      />
      <div className="grid gap-4 lg:grid-cols-2">
        <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-card">
          <h2 className="text-sm font-semibold text-navy-900">Profile</h2>
          <dl className="mt-4 grid gap-4 sm:grid-cols-2 text-sm">
            <Item label="Student number" value={student.studentNumber} />
            <Item label="Email" value={student.email} />
            <Item label="Phone" value={student.phone} />
            <Item label="Department" value={student.department} />
            <Item label="Year of study" value={student.yearOfStudy} />
          </dl>
        </section>
        <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-card">
          <h2 className="text-sm font-semibold text-navy-900">Current room</h2>
          {room ? (
            <div className="mt-4 space-y-2 text-sm">
              <p className="text-lg font-semibold text-navy-900">{room.roomNumber}</p>
              <p className="text-slate-500">Block {room.block} · Floor {room.floor} · {room.roomType}</p>
              <p className="text-slate-500">{room.occupied} occupied · {room.availableSeats} available</p>
              <p className="pt-2 font-medium text-navy-900">Roommates</p>
              {roommates.length ? roommates.map((item) => <p key={item.id}>{item.name}</p>) : <p className="text-slate-500">No current roommate.</p>}
            </div>
          ) : (
            <p className="mt-4 text-sm text-slate-500">No room allocated.</p>
          )}
        </section>
      </div>
      <p className="mt-4 text-sm text-slate-500">
        Guardian, address, account status, fee, complaint and allocation-history details are not part of the current backend APIs.
      </p>
    </div>
  )
}

function Item({ label, value }) {
  return (
    <div>
      <dt className="text-xs uppercase tracking-wide text-slate-400">{label}</dt>
      <dd className="mt-1 text-navy-900">{value || '—'}</dd>
    </div>
  )
}
