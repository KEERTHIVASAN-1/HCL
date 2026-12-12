import PageHeader from '../../components/common/PageHeader'
import EmptyState from '../../components/common/EmptyState'
import ErrorState from '../../components/common/ErrorState'
import LoadingState from '../../components/common/LoadingState'
import { useAuth } from '../../context/AuthContext'
import { useAppData } from '../../context/AppDataContext'

export default function StudentProfilePage() {
  const { user } = useAuth()
  const { studentMap, resources, refresh } = useAppData()
  const student = studentMap[String(user?.studentId || user?.studentNumber || '')]

  if (resources.students.error) return <ErrorState message={resources.students.error} onRetry={refresh.students} />
  if (resources.students.loading) return <LoadingState label="Loading student profile…" />
  if (!student) {
    return (
      <div className="rounded-xl border border-slate-200 bg-white shadow-card">
        <EmptyState title="Student profile unavailable" description="The backend did not return a student record for this account. Authentication is not currently implemented." />
      </div>
    )
  }

  return (
    <div>
      <PageHeader title="Profile" description="Student information retrieved from the backend." />
      <section className="max-w-2xl rounded-xl border border-slate-200 bg-white p-6 shadow-card">
        <dl className="grid gap-4 sm:grid-cols-2 text-sm">
          <Field label="Student ID" value={student.studentNumber} />
          <Field label="Name" value={student.name} />
          <Field label="Email" value={student.email} />
          <Field label="Phone" value={student.phone} />
          <Field label="Department" value={student.department} />
          <Field label="Year" value={student.yearOfStudy} />
        </dl>
      </section>
      <p className="mt-4 text-sm text-slate-500">Guardian and address details are not part of the current backend student response.</p>
    </div>
  )
}

function Field({ label, value }) {
  return (
    <div>
      <dt className="text-xs uppercase tracking-wide text-slate-400">{label}</dt>
      <dd className="mt-1 font-medium text-navy-900">{value || '—'}</dd>
    </div>
  )
}
