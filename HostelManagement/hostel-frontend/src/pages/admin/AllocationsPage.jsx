import { Link } from 'react-router-dom'
import PageHeader from '../../components/common/PageHeader'
import EmptyState from '../../components/common/EmptyState'
import ErrorState from '../../components/common/ErrorState'
import LoadingState from '../../components/common/LoadingState'
import { useAppData } from '../../context/AppDataContext'

export default function AllocationsPage() {
  const { students, roomMap, resources, refresh } = useAppData()
  const error = resources.students.error || resources.rooms.error
  const loading = resources.students.loading || resources.rooms.loading
  const assignedStudents = students.filter((student) => student.roomId)

  if (error) return <ErrorState message={error} onRetry={() => refresh.all()} />
  if (loading) return <LoadingState label="Loading current room assignments…" />

  return (
    <div>
      <PageHeader title="Current room assignments" description="Live student-to-room relationships. The system does not store allocation history." />
      {!assignedStudents.length ? (
        <section className="rounded-xl border border-slate-200 bg-white shadow-card">
          <EmptyState title="No current room assignments" description="Student assignments will appear here after a room is assigned." />
        </section>
      ) : (
        <div className="overflow-x-auto rounded-xl border border-slate-200 bg-white shadow-card">
          <table className="min-w-full divide-y divide-slate-100 text-left text-sm">
            <thead className="bg-slate-50 text-xs uppercase text-slate-500">
              <tr><th className="px-4 py-3">Student</th><th className="px-4 py-3">Student number</th><th className="px-4 py-3">Room</th><th className="px-4 py-3">Block</th></tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {assignedStudents.map((student) => {
                const room = roomMap[String(student.roomId)]
                return (
                  <tr key={student.id}>
                    <td className="px-4 py-3"><Link to={`/students/${student.id}`} className="font-medium text-brand-700">{student.name}</Link></td>
                    <td className="px-4 py-3">{student.studentNumber}</td>
                    <td className="px-4 py-3">{room?.roomNumber || 'Room unavailable'}</td>
                    <td className="px-4 py-3">{room?.block || '—'}</td>
                  </tr>
                )
              })}
            </tbody>
          </table>
        </div>
      )}
    </div>
  )
}
