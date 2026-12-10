import { Link } from 'react-router-dom'
import PageHeader from '../../components/common/PageHeader'
import StatusBadge from '../../components/common/StatusBadge'
import { useAuth } from '../../context/AuthContext'
import { useAppData } from '../../context/AppDataContext'
import { formatCurrency } from '../../utils/formatters'

export default function StudentRoomPage() {
  const { user } = useAuth()
  const { studentMap, roomMap, students } = useAppData()
  const student = studentMap[user.studentId]
  const room = student?.roomId ? roomMap[student.roomId] : null
  const roommates = students.filter((item) => item.roomId === student?.roomId && item.id !== student?.id)

  return (
    <div>
      <PageHeader title="My room" description="Current hostel assignment and roommate details." />
      {room ? (
        <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-card">
          <div className="flex flex-wrap items-center justify-between gap-3">
            <div>
              <p className="text-2xl font-semibold text-navy-900">{room.roomNumber}</p>
              <p className="text-sm text-slate-500">Block {room.block} · Floor {room.floor}</p>
            </div>
            <StatusBadge value={room.status} />
          </div>
          <dl className="mt-6 grid gap-4 sm:grid-cols-3 text-sm">
            <div><p className="text-xs uppercase text-slate-400">Type</p><p>{room.roomType}</p></div>
            <div><p className="text-xs uppercase text-slate-400">Monthly fee</p><p>{formatCurrency(room.monthlyFee)}</p></div>
            <div><p className="text-xs uppercase text-slate-400">Amenities</p><p>{room.amenities.join(', ')}</p></div>
          </dl>
          <h2 className="mt-6 text-sm font-semibold text-navy-900">Roommates</h2>
          <div className="mt-2 space-y-2">
            {roommates.length ? roommates.map((item) => (
              <p key={item.id} className="rounded-lg bg-slate-50 px-3 py-2 text-sm">{item.name} · {item.department} Year {item.yearOfStudy}</p>
            )) : <p className="text-sm text-slate-500">You currently occupy this room without a roommate.</p>}
          </div>
        </section>
      ) : (
        <section className="rounded-xl border border-slate-200 bg-white p-6 text-sm text-slate-600 shadow-card">
          You do not have an active room. Submit an accommodation request from the Apply page.
          <div className="mt-4"><Link to="/apply" className="font-medium text-brand-700">Apply for accommodation</Link></div>
        </section>
      )}
    </div>
  )
}
