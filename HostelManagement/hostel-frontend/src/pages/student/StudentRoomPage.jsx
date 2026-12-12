import { useState } from 'react'
import { Link } from 'react-router-dom'
import PageHeader from '../../components/common/PageHeader'
import EmptyState from '../../components/common/EmptyState'
import ErrorState from '../../components/common/ErrorState'
import LoadingState from '../../components/common/LoadingState'
import ConfirmationDialog from '../../components/common/ConfirmationDialog'
import { useAuth } from '../../context/AuthContext'
import { useAppData } from '../../context/AppDataContext'
import { studentService } from '../../services/studentService'

export default function StudentRoomPage() {
  const { user } = useAuth()
  const { studentMap, roomMap, students, resources, refresh } = useAppData()
  const student = studentMap[String(user?.studentId || user?.studentNumber || '')]
  const room = student?.roomId ? roomMap[String(student.roomId)] : null
  const roommates = students.filter(
    (item) => String(item.roomId) === String(student?.roomId) && String(item.id) !== String(student?.id),
  )
  const [confirmVacate, setConfirmVacate] = useState(false)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')

  if (resources.students.error || resources.rooms.error) {
    return <ErrorState message={resources.students.error || resources.rooms.error} onRetry={() => refresh.all()} />
  }
  if (resources.students.loading || resources.rooms.loading) {
    return <LoadingState label="Loading your room assignment…" />
  }
  if (!student) {
    return (
      <div className="rounded-xl border border-slate-200 bg-white shadow-card">
        <EmptyState title="Student profile unavailable" description="A student record matching the authenticated account was not returned by the backend." />
      </div>
    )
  }

  const vacateRoom = async () => {
    setSaving(true)
    setError('')
    try {
      await studentService.vacateRoom(student.id)
      setConfirmVacate(false)
      await refresh.all()
    } catch (requestError) {
      setError(requestError.message)
    } finally {
      setSaving(false)
    }
  }

  return (
    <div>
      <PageHeader title="My room" description="Current hostel assignment retrieved from the backend." />
      {error ? <div className="mb-4"><ErrorState message={error} /></div> : null}
      {room ? (
        <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-card">
          <div className="flex flex-wrap items-center justify-between gap-3">
            <div>
              <p className="text-2xl font-semibold text-navy-900">{room.roomNumber}</p>
              <p className="text-sm text-slate-500">Block {room.block} · Floor {room.floor}</p>
            </div>
            <p className="text-sm text-slate-600">{room.availableSeats} of {room.capacity} beds available</p>
          </div>
          <dl className="mt-6 grid gap-4 sm:grid-cols-2 text-sm">
            <div><p className="text-xs uppercase text-slate-400">Type</p><p>{room.roomType}</p></div>
            <div><p className="text-xs uppercase text-slate-400">Occupied</p><p>{room.occupied}</p></div>
          </dl>
          <h2 className="mt-6 text-sm font-semibold text-navy-900">Roommates</h2>
          <div className="mt-2 space-y-2">
            {roommates.length ? roommates.map((item) => (
              <p key={item.id} className="rounded-lg bg-slate-50 px-3 py-2 text-sm">{item.name} · {item.department} Year {item.yearOfStudy}</p>
            )) : <p className="text-sm text-slate-500">You currently occupy this room without a roommate.</p>}
          </div>
          <button type="button" onClick={() => setConfirmVacate(true)} className="mt-6 rounded-lg border border-red-200 px-4 py-2 text-sm font-semibold text-red-700">
            Vacate room
          </button>
        </section>
      ) : (
        <section className="rounded-xl border border-slate-200 bg-white p-6 text-sm text-slate-600 shadow-card">
          No room is currently assigned to your student record.
          <div className="mt-4"><Link to="/apply" className="font-medium text-brand-700">Accommodation application status</Link></div>
        </section>
      )}
      <ConfirmationDialog
        open={confirmVacate}
        title="Vacate current room"
        message="Remove the current room assignment from your student record?"
        confirmLabel="Vacate room"
        loading={saving}
        onClose={() => setConfirmVacate(false)}
        onConfirm={vacateRoom}
      />
    </div>
  )
}
