import PageHeader from '../../components/common/PageHeader'
import { useAuth } from '../../context/AuthContext'
import { useAppData } from '../../context/AppDataContext'

export default function StudentProfilePage() {
  const { user } = useAuth()
  const { studentMap } = useAppData()
  const student = studentMap[user.studentId]

  return (
    <div>
      <PageHeader title="Profile" description="Resident information used across allocation, fees and complaints." />
      <section className="max-w-2xl rounded-xl border border-slate-200 bg-white p-6 shadow-card">
        <dl className="grid gap-4 sm:grid-cols-2 text-sm">
          <Field label="Student ID" value={student?.id} />
          <Field label="Name" value={student?.name} />
          <Field label="Email" value={student?.email} />
          <Field label="Phone" value={student?.phone} />
          <Field label="Department" value={student?.department} />
          <Field label="Year" value={student?.yearOfStudy} />
          <Field label="Guardian" value={student?.guardian} />
          <Field label="Address" value={student?.address} />
        </dl>
      </section>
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
