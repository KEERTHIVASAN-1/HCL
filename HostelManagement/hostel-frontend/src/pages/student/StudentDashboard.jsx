import { Link } from 'react-router-dom'
import PageHeader from '../../components/common/PageHeader'
import EmptyState from '../../components/common/EmptyState'
import ErrorState from '../../components/common/ErrorState'
import LoadingState from '../../components/common/LoadingState'
import { useAuth } from '../../context/AuthContext'
import { useAppData } from '../../context/AppDataContext'

export default function StudentDashboard() {
  const { user } = useAuth()
  const { studentMap, roomMap, resources, refresh, students } = useAppData()
  const student = studentMap[String(user?.studentId || user?.studentNumber || '')]
  const hasError = resources.students.error || resources.rooms.error

  if (hasError) return <ErrorState message={hasError} onRetry={() => refresh.all()} />
  if (resources.students.loading || resources.rooms.loading) {
    return <LoadingState label="Loading your student and room records…" />
  }
  if (!student) {
    return (
      <div className="rounded-xl border border-slate-200 bg-white shadow-card">
        <EmptyState title="Student profile unavailable" description="A student profile matching the authenticated account was not returned by the backend. Authentication is not currently implemented." />
      </div>
    )
  }

  const room = student.roomId ? roomMap[String(student.roomId)] : null
  const roommates = students.filter(
    (item) => String(item.roomId) === String(student.roomId) && String(item.id) !== String(student.id),
  )

  return (
    <div>
      <PageHeader
        title={`Welcome, ${student.name}`}
        description="Your profile and current room assignment, loaded from the backend."
        actions={<Link to="/my-room" className="rounded-lg bg-brand-600 px-3 py-2 text-sm font-semibold text-white">View my room</Link>}
      />
      <div className="grid gap-4 lg:grid-cols-2">
        <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-card">
          <h2 className="text-sm font-semibold text-navy-900">Profile</h2>
          <p className="mt-3 text-lg font-semibold text-navy-900">{student.name}</p>
          <p className="text-sm text-slate-500">{student.studentNumber} · {student.department || 'Department not provided'} · Year {student.yearOfStudy ?? '—'}</p>
          <p className="mt-2 text-sm text-slate-500">{student.email}</p>
        </section>
        <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-card">
          <h2 className="text-sm font-semibold text-navy-900">Current room</h2>
          {room ? (
            <div className="mt-3">
              <p className="text-lg font-semibold text-navy-900">{room.roomNumber}</p>
              <p className="text-sm text-slate-500">Block {room.block} · Floor {room.floor} · {room.roomType}</p>
              <p className="mt-3 text-xs font-semibold uppercase text-slate-400">Roommates</p>
              {roommates.length ? roommates.map((item) => <p key={item.id} className="text-sm">{item.name}</p>) : <p className="text-sm text-slate-500">No roommate assigned.</p>}
            </div>
          ) : (
            <p className="mt-3 text-sm text-slate-500">No room allocated yet.</p>
          )}
        </section>
      </div>
      <p className="mt-5 text-sm text-slate-500">
        Fees, applications, complaints and allocation history are not shown because their backend APIs are not implemented.
      </p>
    </div>
  )
}
