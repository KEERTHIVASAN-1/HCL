import { useEffect, useState } from 'react'
import { BedDouble, Users } from 'lucide-react'
import PageHeader from '../../components/common/PageHeader'
import EmptyState from '../../components/common/EmptyState'
import ErrorState from '../../components/common/ErrorState'
import LoadingState from '../../components/common/LoadingState'
import FormField, { inputClass } from '../../components/forms/FormField'
import { useAppData } from '../../context/AppDataContext'
import { roomService } from '../../services/roomService'
import { studentService } from '../../services/studentService'

export default function SmartAllocationPage() {
  const { students, resources, refresh } = useAppData()
  const [availableRooms, setAvailableRooms] = useState([])
  const [roomsLoading, setRoomsLoading] = useState(true)
  const [roomsError, setRoomsError] = useState('')
  const [roomsRequest, setRoomsRequest] = useState(0)
  const [studentId, setStudentId] = useState('')
  const [roomId, setRoomId] = useState('')
  const [saving, setSaving] = useState(false)
  const [actionError, setActionError] = useState('')
  const [message, setMessage] = useState('')
  const unassignedStudents = students.filter((student) => !student.roomId)

  useEffect(() => {
    let active = true
    roomService.getAvailable()
      .then((records) => {
        if (!Array.isArray(records)) throw new Error('The backend returned an invalid available rooms response.')
        if (active) {
          setAvailableRooms(records)
          setRoomsError('')
        }
      })
      .catch((error) => {
        if (active) setRoomsError(error.message)
      })
      .finally(() => {
        if (active) setRoomsLoading(false)
      })
    return () => {
      active = false
    }
  }, [roomsRequest])

  const retryAvailableRooms = () => {
    setRoomsLoading(true)
    setRoomsError('')
    setRoomsRequest((current) => current + 1)
  }

  const assignRoom = async (event) => {
    event.preventDefault()
    if (!studentId || !roomId) return
    setSaving(true)
    setActionError('')
    setMessage('')
    try {
      await studentService.assignRoom(studentId, roomId)
      setMessage('Room assignment saved.')
      setStudentId('')
      setRoomId('')
      await Promise.all([refresh.students(), refresh.rooms()])
      retryAvailableRooms()
    } catch (error) {
      setActionError(error.message)
    } finally {
      setSaving(false)
    }
  }

  const dataError = resources.students.error
  if (dataError) return <ErrorState message={dataError} onRetry={refresh.students} />
  if (resources.students.loading || roomsLoading) return <LoadingState label="Loading students and available rooms…" />
  if (roomsError) {
    return (
      <div>
        <PageHeader title="Room assignment" description="Assign an unassigned student to a room with available capacity." />
        <ErrorState message={roomsError} onRetry={retryAvailableRooms} />
      </div>
    )
  }

  return (
    <div>
      <PageHeader
        title="Room assignment"
        description="Assign an unassigned student to a room with available capacity. The backend enforces room capacity."
      />
      {roomsError ? <div className="mb-4"><ErrorState message={roomsError} onRetry={retryAvailableRooms} /></div> : null}
      {actionError ? <div className="mb-4"><ErrorState message={actionError} /></div> : null}
      {message ? <p className="mb-4 rounded-lg bg-emerald-50 px-3 py-2 text-sm text-emerald-800">{message}</p> : null}
      {!unassignedStudents.length ? (
        <div className="rounded-xl border border-slate-200 bg-white shadow-card">
          <EmptyState icon={Users} title="No unassigned students" description="All student records currently have a room assignment, or no student records have been created." />
        </div>
      ) : !availableRooms.length ? (
        <div className="rounded-xl border border-slate-200 bg-white shadow-card">
          <EmptyState icon={BedDouble} title="No rooms available" description="There are no rooms with remaining capacity." />
        </div>
      ) : (
        <form onSubmit={assignRoom} className="max-w-2xl rounded-xl border border-slate-200 bg-white p-5 shadow-card">
          <div className="grid gap-4 sm:grid-cols-2">
            <FormField label="Unassigned student">
              <select className={inputClass} value={studentId} onChange={(event) => setStudentId(event.target.value)} required>
                <option value="">Select a student</option>
                {unassignedStudents.map((student) => (
                  <option key={student.id} value={student.id}>{student.studentNumber} · {student.name}</option>
                ))}
              </select>
            </FormField>
            <FormField label="Room with available capacity">
              <select className={inputClass} value={roomId} onChange={(event) => setRoomId(event.target.value)} required>
                <option value="">Select a room</option>
                {availableRooms.map((room) => (
                  <option key={room.id} value={room.id}>
                    {room.roomNumber} · Block {room.block} · {room.availableSeats} available
                  </option>
                ))}
              </select>
            </FormField>
          </div>
          <button type="submit" disabled={saving} className="mt-4 rounded-lg bg-brand-600 px-4 py-2 text-sm font-semibold text-white disabled:opacity-60">
            {saving ? 'Assigning…' : 'Assign room'}
          </button>
        </form>
      )}
    </div>
  )
}
