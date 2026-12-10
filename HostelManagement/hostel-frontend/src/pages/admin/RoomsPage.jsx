import { useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Building2 } from 'lucide-react'
import PageHeader from '../../components/common/PageHeader'
import SearchBar from '../../components/common/SearchBar'
import FilterPanel from '../../components/common/FilterPanel'
import DataTable from '../../components/tables/DataTable'
import StatusBadge from '../../components/common/StatusBadge'
import FormDialog from '../../components/common/FormDialog'
import FormField, { inputClass } from '../../components/forms/FormField'
import { useAppData } from '../../context/AppDataContext'
import { useAuth } from '../../context/AuthContext'
import { usePagination } from '../../hooks/usePagination'
import { roomService } from '../../services/roomService'
import { BLOCKS, FEE_BY_ROOM_TYPE, GENDERS, ROOM_STATUSES, ROOM_TYPES } from '../../utils/constants'
import OccupancyBar from '../../components/common/OccupancyBar'
import { formatCurrency } from '../../utils/formatters'
import { hasErrors, validateRoom } from '../../utils/validators'

const emptyForm = {
  roomNumber: '',
  block: 'A',
  floor: 1,
  roomType: 'Double',
  capacity: 2,
  occupied: 0,
  monthlyFee: FEE_BY_ROOM_TYPE.Double,
  status: 'Available',
  gender: 'Female',
}

export default function RoomsPage() {
  const { rooms } = useAppData()
  const { user } = useAuth()
  const navigate = useNavigate()
  const canMutate = user.role === 'ADMIN'
  const [query, setQuery] = useState('')
  const [block, setBlock] = useState('all')
  const [type, setType] = useState('all')
  const [availability, setAvailability] = useState('all')
  const [dialog, setDialog] = useState(null)
  const [form, setForm] = useState(emptyForm)
  const [errors, setErrors] = useState({})
  const [saving, setSaving] = useState(false)

  const filtered = useMemo(() => {
    return rooms.filter((room) => {
      const haystack = `${room.roomNumber} ${room.block} ${room.roomType}`.toLowerCase()
      const available = room.capacity - room.occupied
      const matchesAvail =
        availability === 'all' ||
        (availability === 'available' && available > 0 && room.status !== 'Maintenance') ||
        (availability === 'full' && available <= 0) ||
        (availability === 'maintenance' && room.status === 'Maintenance')
      return haystack.includes(query.toLowerCase()) && (block === 'all' || room.block === block) && (type === 'all' || room.roomType === type) && matchesAvail
    })
  }, [rooms, query, block, type, availability])

  const pager = usePagination(filtered)

  const save = async () => {
    const nextErrors = validateRoom(form)
    setErrors(nextErrors)
    if (hasErrors(nextErrors)) return
    setSaving(true)
    try {
      if (dialog === 'create') await roomService.create(form)
      else await roomService.update(form.id, form)
      setDialog(null)
    } finally {
      setSaving(false)
    }
  }

  return (
    <div>
      <PageHeader
        title="Rooms"
        description="Capacity, occupancy and monthly fee by block. Occupancy bars are visual only; capacity rules will be enforced in Spring Boot."
        actions={
          canMutate ? (
            <button type="button" onClick={() => { setForm(emptyForm); setDialog('create') }} className="rounded-lg bg-brand-600 px-3 py-2 text-sm font-semibold text-white">
              Add room
            </button>
          ) : null
        }
      />
      <div className="mb-4 flex flex-col gap-3 rounded-xl border border-slate-200 bg-white p-4 shadow-card lg:flex-row lg:items-end">
        <SearchBar value={query} onChange={setQuery} placeholder="Search room number or block" />
        <FilterPanel
          filters={[
            { label: 'Block', value: block, onChange: setBlock, options: [{ value: 'all', label: 'All blocks' }, ...BLOCKS.map((item) => ({ value: item, label: `Block ${item}` }))] },
            { label: 'Room type', value: type, onChange: setType, options: [{ value: 'all', label: 'All types' }, ...ROOM_TYPES.map((item) => ({ value: item, label: item }))] },
            { label: 'Availability', value: availability, onChange: setAvailability, options: [{ value: 'all', label: 'All rooms' }, { value: 'available', label: 'Has beds' }, { value: 'full', label: 'Full' }, { value: 'maintenance', label: 'Maintenance' }] },
          ]}
        />
      </div>
      <DataTable
        emptyIcon={Building2}
        columns={[
          { key: 'roomNumber', header: 'Room' },
          { key: 'block', header: 'Block' },
          { key: 'floor', header: 'Floor' },
          { key: 'roomType', header: 'Type' },
          { key: 'capacity', header: 'Capacity' },
          { key: 'occupied', header: 'Occupied' },
          { key: 'available', header: 'Available', render: (row) => row.capacity - row.occupied },
          { key: 'monthlyFee', header: 'Monthly fee', render: (row) => formatCurrency(row.monthlyFee) },
          {
            key: 'occupancy',
            header: 'Occupancy',
            render: (row) => <OccupancyBar occupied={row.occupied} capacity={row.capacity} />,
          },
          { key: 'status', header: 'Status', render: (row) => <StatusBadge value={row.status} /> },
          {
            key: 'actions',
            header: 'Actions',
            render: (row) => (
              <div className="flex gap-2" onClick={(event) => event.stopPropagation()}>
                <button type="button" className="text-sm font-medium text-brand-700" onClick={() => navigate(`/rooms/${row.id}`)}>View</button>
                {canMutate ? (
                  <button type="button" className="text-sm font-medium text-slate-600" onClick={() => { setForm(row); setDialog('edit') }}>Edit</button>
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

      <FormDialog
        open={Boolean(dialog)}
        title={dialog === 'create' ? 'Add room' : 'Edit room'}
        onClose={() => setDialog(null)}
        footer={
          <div className="flex justify-end gap-3">
            <button type="button" className="rounded-lg border px-4 py-2 text-sm" onClick={() => setDialog(null)}>Cancel</button>
            <button type="button" onClick={save} disabled={saving} className="rounded-lg bg-brand-600 px-4 py-2 text-sm font-semibold text-white">{saving ? 'Saving…' : 'Save room'}</button>
          </div>
        }
      >
        <div className="grid gap-4 sm:grid-cols-2">
          <FormField label="Room number" error={errors.roomNumber}>
            <input className={inputClass} value={form.roomNumber} onChange={(event) => setForm({ ...form, roomNumber: event.target.value, id: event.target.value })} />
          </FormField>
          <FormField label="Block" error={errors.block}>
            <select className={inputClass} value={form.block} onChange={(event) => setForm({ ...form, block: event.target.value })}>
              {BLOCKS.map((item) => <option key={item}>{item}</option>)}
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
                const capacity = { Single: 1, Double: 2, Triple: 3, 'Four-sharing': 4 }[roomType]
                setForm({ ...form, roomType, capacity, monthlyFee: FEE_BY_ROOM_TYPE[roomType] })
              }}
            >
              {ROOM_TYPES.map((item) => <option key={item}>{item}</option>)}
            </select>
          </FormField>
          <FormField label="Capacity" error={errors.capacity}>
            <input type="number" className={inputClass} value={form.capacity} onChange={(event) => setForm({ ...form, capacity: Number(event.target.value) })} />
          </FormField>
          <FormField label="Monthly fee" error={errors.monthlyFee}>
            <input type="number" className={inputClass} value={form.monthlyFee} onChange={(event) => setForm({ ...form, monthlyFee: Number(event.target.value) })} />
          </FormField>
          <FormField label="Status">
            <select className={inputClass} value={form.status} onChange={(event) => setForm({ ...form, status: event.target.value })}>
              {ROOM_STATUSES.map((item) => <option key={item}>{item}</option>)}
            </select>
          </FormField>
          <FormField label="Gender wing">
            <select className={inputClass} value={form.gender} onChange={(event) => setForm({ ...form, gender: event.target.value })}>
              {GENDERS.map((item) => <option key={item}>{item}</option>)}
            </select>
          </FormField>
        </div>
      </FormDialog>
    </div>
  )
}
