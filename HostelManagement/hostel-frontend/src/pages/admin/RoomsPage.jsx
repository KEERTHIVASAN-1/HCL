import { useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Building2 } from 'lucide-react'
import PageHeader from '../../components/common/PageHeader'
import SearchBar from '../../components/common/SearchBar'
import FilterPanel from '../../components/common/FilterPanel'
import DataTable from '../../components/tables/DataTable'
import FormDialog from '../../components/common/FormDialog'
import ErrorState from '../../components/common/ErrorState'
import FormField, { inputClass } from '../../components/forms/FormField'
import { useAppData } from '../../context/AppDataContext'
import { useAuth } from '../../context/AuthContext'
import { usePagination } from '../../hooks/usePagination'
import { roomService } from '../../services/roomService'
import { ROOM_TYPES } from '../../utils/constants'
import OccupancyBar from '../../components/common/OccupancyBar'
import { hasErrors, validateRoom } from '../../utils/validators'

const emptyForm = {
  roomNumber: '',
  hostelBlockId: '',
  floor: 1,
  roomType: 'Double',
  capacity: 2,
}

const capacityByRoomType = { Single: 1, Double: 2, Triple: 3, 'Four-sharing': 4 }

export default function RoomsPage() {
  const { rooms, hostelBlocks, resources, refresh } = useAppData()
  const { user } = useAuth()
  const navigate = useNavigate()
  const canMutate = user?.role === 'ADMIN'
  const [query, setQuery] = useState('')
  const [blockId, setBlockId] = useState('all')
  const [type, setType] = useState('all')
  const [availability, setAvailability] = useState('all')
  const [dialog, setDialog] = useState(null)
  const [form, setForm] = useState(emptyForm)
  const [errors, setErrors] = useState({})
  const [saving, setSaving] = useState(false)
  const [serverError, setServerError] = useState('')

  const filtered = useMemo(() => {
    return rooms.filter((room) => {
      const haystack = `${room.roomNumber} ${room.block} ${room.roomType}`.toLowerCase()
      const availableSeats = Number(room.availableSeats ?? room.capacity - room.occupied)
      const matchesAvailability =
        availability === 'all' ||
        (availability === 'available' && availableSeats > 0) ||
        (availability === 'full' && availableSeats <= 0)
      return (
        haystack.includes(query.toLowerCase()) &&
        (blockId === 'all' || String(room.hostelBlockId) === blockId) &&
        (type === 'all' || room.roomType === type) &&
        matchesAvailability
      )
    })
  }, [rooms, query, blockId, type, availability])

  const pager = usePagination(filtered)

  const openCreate = () => {
    setForm({ ...emptyForm, hostelBlockId: hostelBlocks[0] ? String(hostelBlocks[0].id) : '' })
    setErrors({})
    setServerError('')
    setDialog('create')
  }

  const save = async () => {
    const nextErrors = validateRoom(form)
    setErrors(nextErrors)
    if (hasErrors(nextErrors)) return
    setSaving(true)
    setServerError('')
    try {
      const payload = {
        roomNumber: form.roomNumber.trim(),
        floor: Number(form.floor),
        roomType: form.roomType,
        capacity: Number(form.capacity),
        hostelBlockId: Number(form.hostelBlockId),
      }
      if (dialog === 'create') await roomService.create(payload)
      else await roomService.update(form.id, payload)
      setDialog(null)
      await refresh.rooms()
    } catch (error) {
      setServerError(error.message)
    } finally {
      setSaving(false)
    }
  }

  return (
    <div>
      <PageHeader
        title="Rooms"
        description="Room capacity and occupancy retrieved from the Spring Boot API."
        actions={
          canMutate ? (
            <button
              type="button"
              onClick={openCreate}
              disabled={resources.hostelBlocks.loading || hostelBlocks.length === 0 || Boolean(resources.hostelBlocks.error)}
              className="rounded-lg bg-brand-600 px-3 py-2 text-sm font-semibold text-white disabled:opacity-50"
            >
              Add room
            </button>
          ) : null
        }
      />
      {resources.hostelBlocks.error ? (
        <div className="mb-4">
          <ErrorState message={resources.hostelBlocks.error} onRetry={refresh.hostelBlocks} />
        </div>
      ) : null}
      {!resources.hostelBlocks.loading && !resources.hostelBlocks.error && hostelBlocks.length === 0 ? (
        <div className="mb-4 rounded-xl border border-slate-200 bg-white shadow-card">
          <p className="p-4 text-sm text-slate-600">No hostel blocks created yet.</p>
        </div>
      ) : null}
      {resources.rooms.error ? (
        <div className="mb-4">
          <ErrorState message={resources.rooms.error} onRetry={refresh.rooms} />
        </div>
      ) : null}
      {serverError ? (
        <div className="mb-4">
          <ErrorState message={serverError} />
        </div>
      ) : null}
      <div className="mb-4 flex flex-col gap-3 rounded-xl border border-slate-200 bg-white p-4 shadow-card lg:flex-row lg:items-end">
        <SearchBar value={query} onChange={setQuery} placeholder="Search room number or block" />
        <FilterPanel
          filters={[
            {
              label: 'Block',
              value: blockId,
              onChange: setBlockId,
              options: [
                { value: 'all', label: 'All blocks' },
                ...hostelBlocks.map((item) => ({
                  value: String(item.id),
                  label: item.name || `Block ${item.code}`,
                })),
              ],
            },
            {
              label: 'Room type',
              value: type,
              onChange: setType,
              options: [{ value: 'all', label: 'All types' }, ...ROOM_TYPES.map((item) => ({ value: item, label: item }))],
            },
            {
              label: 'Availability',
              value: availability,
              onChange: setAvailability,
              options: [
                { value: 'all', label: 'All rooms' },
                { value: 'available', label: 'Has beds' },
                { value: 'full', label: 'Full' },
              ],
            },
          ]}
        />
      </div>
      {!resources.rooms.error ? (
        <DataTable
          emptyIcon={Building2}
          emptyTitle={rooms.length ? 'No matching rooms.' : 'No rooms available.'}
          emptyDescription={rooms.length ? 'Try adjusting search or filters.' : 'Room records will appear here after they are created.'}
          loading={resources.rooms.loading}
          columns={[
            { key: 'roomNumber', header: 'Room' },
            { key: 'block', header: 'Block' },
            { key: 'floor', header: 'Floor' },
            { key: 'roomType', header: 'Type' },
            { key: 'capacity', header: 'Capacity' },
            { key: 'occupied', header: 'Occupied' },
            { key: 'availableSeats', header: 'Available' },
            {
              key: 'occupancy',
              header: 'Occupancy',
              render: (row) => <OccupancyBar occupied={row.occupied} capacity={row.capacity} />,
            },
            {
              key: 'actions',
              header: 'Actions',
              render: (row) => (
                <div className="flex gap-2" onClick={(event) => event.stopPropagation()}>
                  <button type="button" className="text-sm font-medium text-brand-700" onClick={() => navigate(`/rooms/${row.id}`)}>View</button>
                  {canMutate ? (
                    <button
                      type="button"
                      className="text-sm font-medium text-slate-600"
                      onClick={() => {
                        setForm({ ...row, hostelBlockId: String(row.hostelBlockId) })
                        setErrors({})
                        setServerError('')
                        setDialog('edit')
                      }}
                    >
                      Edit
                    </button>
                  ) : null}
                </div>
              ),
            },
          ]}
          rows={pager.pageItems}
          page={pager.page}
          totalPages={pager.totalPages}
          total={pager.total}
          onPageChange={pager.setPage}
          onRowClick={(row) => navigate(`/rooms/${row.id}`)}
        />
      ) : null}

      <FormDialog
        open={Boolean(dialog)}
        title={dialog === 'create' ? 'Add room' : 'Edit room'}
        onClose={() => setDialog(null)}
        footer={
          <div className="flex justify-end gap-3">
            <button type="button" className="rounded-lg border px-4 py-2 text-sm" onClick={() => setDialog(null)}>Cancel</button>
            <button type="button" onClick={save} disabled={saving || hostelBlocks.length === 0} className="rounded-lg bg-brand-600 px-4 py-2 text-sm font-semibold text-white disabled:opacity-50">
              {saving ? 'Saving…' : 'Save room'}
            </button>
          </div>
        }
      >
        <div className="grid gap-4 sm:grid-cols-2">
          <FormField label="Room number" error={errors.roomNumber}>
            <input className={inputClass} value={form.roomNumber} onChange={(event) => setForm({ ...form, roomNumber: event.target.value })} />
          </FormField>
          <FormField label="Block" error={errors.hostelBlockId}>
            <select className={inputClass} value={form.hostelBlockId} onChange={(event) => setForm({ ...form, hostelBlockId: event.target.value })}>
              <option value="">Select a hostel block</option>
              {hostelBlocks.map((item) => <option key={item.id} value={item.id}>{item.name} ({item.code})</option>)}
            </select>
          </FormField>
          <FormField label="Floor" error={errors.floor}>
            <input type="number" className={inputClass} value={form.floor} onChange={(event) => setForm({ ...form, floor: Number(event.target.value) })} />
          </FormField>
          <FormField label="Room type" error={errors.roomType}>
            <select
              className={inputClass}
              value={form.roomType}
              onChange={(event) => {
                const roomType = event.target.value
                setForm({ ...form, roomType, capacity: capacityByRoomType[roomType] || form.capacity })
              }}
            >
              {ROOM_TYPES.map((item) => <option key={item}>{item}</option>)}
            </select>
          </FormField>
          <FormField label="Capacity" error={errors.capacity}>
            <input type="number" className={inputClass} value={form.capacity} onChange={(event) => setForm({ ...form, capacity: Number(event.target.value) })} />
          </FormField>
        </div>
      </FormDialog>
    </div>
  )
}
