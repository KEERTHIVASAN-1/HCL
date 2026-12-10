import { Link } from 'react-router-dom'
import PageHeader from '../../components/common/PageHeader'
import StatusBadge from '../../components/common/StatusBadge'
import { useAuth } from '../../context/AuthContext'
import { useAppData } from '../../context/AppDataContext'
import { formatCurrency, formatDate } from '../../utils/formatters'

export default function StudentDashboard() {
  const { user } = useAuth()
  const { studentMap, roomMap, students, applications, fees, complaints, allocations } = useAppData()
  const student = studentMap[user.studentId] || Object.values(studentMap)[0]
  const room = student?.roomId ? roomMap[student.roomId] : null
  const roommates = students.filter((item) => item.roomId === student?.roomId && item.id !== student?.id)
  const application = applications.find((item) => item.studentId === student?.id)
  const fee = fees.find((item) => item.studentId === student?.id)
  const myComplaints = complaints.filter((item) => item.studentId === student?.id).slice(0, 3)
  const history = allocations.filter((item) => item.studentId === student?.id)

  return (
    <div>
      <PageHeader
        title={`Welcome, ${student?.name || user.name}`}
        description="Your room, fees, applications and complaints in one place. Administrative tools are hidden from this role."
        actions={<Link to="/my-complaints" className="rounded-lg bg-brand-600 px-3 py-2 text-sm font-semibold text-white">Submit a complaint</Link>}
      />
      <div className="grid gap-4 lg:grid-cols-3">
        <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-card">
          <h2 className="text-sm font-semibold text-navy-900">Profile</h2>
          <p className="mt-3 text-lg font-semibold text-navy-900">{student?.name}</p>
          <p className="text-sm text-slate-500">{student?.id} · {student?.department} · Year {student?.yearOfStudy}</p>
          <p className="mt-2 text-sm text-slate-500">{student?.email}</p>
        </section>
        <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-card">
          <h2 className="text-sm font-semibold text-navy-900">Current room</h2>
          {room ? (
            <div className="mt-3">
              <p className="text-lg font-semibold text-navy-900">{room.roomNumber}</p>
              <p className="text-sm text-slate-500">Block {room.block} · Floor {room.floor} · {room.roomType}</p>
              <div className="mt-2"><StatusBadge value={student.allocationStatus} /></div>
              <p className="mt-3 text-xs font-semibold uppercase text-slate-400">Roommates</p>
              {roommates.length ? roommates.map((item) => <p key={item.id} className="text-sm">{item.name}</p>) : <p className="text-sm text-slate-500">No roommate assigned.</p>}
            </div>
          ) : (
            <p className="mt-3 text-sm text-slate-500">No room allocated yet.</p>
          )}
        </section>
        <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-card">
          <h2 className="text-sm font-semibold text-navy-900">Status snapshot</h2>
          <div className="mt-3 space-y-3 text-sm">
            <div className="flex items-center justify-between"><span>Application</span><StatusBadge value={application?.status || 'Not submitted'} /></div>
            <div className="flex items-center justify-between"><span>Fee</span><StatusBadge value={fee?.status || 'No invoice'} /></div>
            {fee ? <p className="text-slate-500">{formatCurrency(fee.amount)} due {formatDate(fee.dueDate)}</p> : null}
          </div>
        </section>
      </div>
      <div className="mt-4 grid gap-4 lg:grid-cols-2">
        <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-card">
          <div className="mb-3 flex items-center justify-between">
            <h2 className="text-sm font-semibold text-navy-900">Recent complaints</h2>
            <Link to="/my-complaints" className="text-xs font-medium text-brand-700">View all</Link>
          </div>
          <div className="space-y-2">
            {myComplaints.length ? myComplaints.map((item) => (
              <div key={item.id} className="flex items-center justify-between rounded-lg bg-slate-50 px-3 py-2 text-sm">
                <span>{item.category}</span>
                <StatusBadge value={item.status} />
              </div>
            )) : <p className="text-sm text-slate-500">You have not submitted any complaints.</p>}
          </div>
        </section>
        <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-card">
          <h2 className="text-sm font-semibold text-navy-900">Allocation history</h2>
          <div className="mt-3 space-y-2">
            {history.map((item) => (
              <p key={item.id} className="rounded-lg bg-slate-50 px-3 py-2 text-sm">{item.roomId} · {formatDate(item.allocatedOn)}</p>
            ))}
          </div>
        </section>
      </div>
    </div>
  )
}
