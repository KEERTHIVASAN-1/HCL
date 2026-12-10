import { Link, useNavigate, useParams } from 'react-router-dom'
import PageHeader from '../../components/common/PageHeader'
import StatusBadge from '../../components/common/StatusBadge'
import EmptyState from '../../components/common/EmptyState'
import { useAppData } from '../../context/AppDataContext'
import { formatCurrency, formatDate } from '../../utils/formatters'

export default function StudentDetailsPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const { studentMap, roomMap, allocations, complaints, fees, students } = useAppData()
  const student = studentMap[id]

  if (!student) {
    return <EmptyState title="Student not found" description="The record may have been removed from the demo store." action={<button type="button" onClick={() => navigate('/students')} className="text-sm font-medium text-brand-700">Back to students</button>} />
  }

  const room = student.roomId ? roomMap[student.roomId] : null
  const roommates = students.filter((item) => item.roomId === student.roomId && item.id !== student.id)
  const history = allocations.filter((item) => item.studentId === student.id)
  const studentFees = fees.filter((item) => item.studentId === student.id)
  const studentComplaints = complaints.filter((item) => item.studentId === student.id)

  return (
    <div>
      <PageHeader
        title={student.name}
        description={`${student.id} · ${student.department} · Year ${student.yearOfStudy}`}
        actions={<Link to="/students" className="rounded-lg border px-3 py-2 text-sm">Back</Link>}
      />
      <div className="grid gap-4 lg:grid-cols-3">
        <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-card lg:col-span-2">
          <h2 className="text-sm font-semibold text-navy-900">Profile</h2>
          <dl className="mt-4 grid gap-4 sm:grid-cols-2 text-sm">
            <Item label="Email" value={student.email} />
            <Item label="Phone" value={student.phone} />
            <Item label="Gender" value={student.gender} />
            <Item label="Joined" value={formatDate(student.joinedOn)} />
            <Item label="Guardian" value={student.guardian} />
            <Item label="Guardian phone" value={student.guardianPhone} />
            <Item label="Address" value={student.address} />
            <Item label="Account" value={<StatusBadge value={student.accountStatus} />} />
          </dl>
        </section>
        <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-card">
          <h2 className="text-sm font-semibold text-navy-900">Current room</h2>
          {room ? (
            <div className="mt-4 space-y-2 text-sm">
              <p className="text-lg font-semibold text-navy-900">{room.roomNumber}</p>
              <p className="text-slate-500">Block {room.block} · Floor {room.floor} · {room.roomType}</p>
              <StatusBadge value={student.allocationStatus} />
              <p className="text-slate-500">Monthly fee {formatCurrency(room.monthlyFee)}</p>
              <p className="pt-2 font-medium text-navy-900">Roommates</p>
              {roommates.length ? roommates.map((item) => <p key={item.id}>{item.name}</p>) : <p className="text-slate-500">No current roommate.</p>}
            </div>
          ) : (
            <p className="mt-4 text-sm text-slate-500">No room allocated yet.</p>
          )}
        </section>
      </div>
      <div className="mt-4 grid gap-4 lg:grid-cols-3">
        <MiniList title="Allocation history" rows={history} render={(item) => `${item.roomId} · ${formatDate(item.allocatedOn)}`} />
        <MiniList title="Fees" rows={studentFees} render={(item) => `${formatCurrency(item.amount)} · ${item.status}`} />
        <MiniList title="Complaints" rows={studentComplaints} render={(item) => `${item.category} · ${item.status}`} />
      </div>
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

function MiniList({ title, rows, render }) {
  return (
    <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-card">
      <h2 className="text-sm font-semibold text-navy-900">{title}</h2>
      <div className="mt-3 space-y-2 text-sm">
        {rows.length ? rows.map((row) => <p key={row.id} className="rounded-lg bg-slate-50 px-3 py-2">{render(row)}</p>) : <p className="text-slate-500">No records.</p>}
      </div>
    </section>
  )
}
