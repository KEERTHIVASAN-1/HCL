import { useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Users } from 'lucide-react'
import PageHeader from '../../components/common/PageHeader'
import SearchBar from '../../components/common/SearchBar'
import FilterPanel from '../../components/common/FilterPanel'
import DataTable from '../../components/tables/DataTable'
import StatusBadge from '../../components/common/StatusBadge'
import FormDialog from '../../components/common/FormDialog'
import ConfirmationDialog from '../../components/common/ConfirmationDialog'
import FormField, { inputClass } from '../../components/forms/FormField'
import { useAppData } from '../../context/AppDataContext'
import { useAuth } from '../../context/AuthContext'
import { usePagination } from '../../hooks/usePagination'
import { studentService } from '../../services/studentService'
import { ACCOUNT_STATUSES, DEPARTMENTS, GENDERS, YEARS } from '../../utils/constants'
import { hasErrors, validateStudent } from '../../utils/validators'

const emptyForm = {
  name: '',
  email: '',
  phone: '',
  department: 'CSE',
  yearOfStudy: 1,
  gender: 'Female',
  guardian: '',
  guardianPhone: '',
  address: '',
  accountStatus: 'Active',
}

export default function StudentsPage() {
  const { students } = useAppData()
  const { user } = useAuth()
  const navigate = useNavigate()
  const canMutate = user.role === 'ADMIN'
  const [query, setQuery] = useState('')
  const [department, setDepartment] = useState('all')
  const [year, setYear] = useState('all')
  const [allocation, setAllocation] = useState('all')
  const [dialog, setDialog] = useState(null)
  const [form, setForm] = useState(emptyForm)
  const [errors, setErrors] = useState({})
  const [saving, setSaving] = useState(false)
  const [toDelete, setToDelete] = useState(null)

  const filtered = useMemo(() => {
    return students.filter((item) => {
      const haystack = `${item.id} ${item.name} ${item.email} ${item.phone}`.toLowerCase()
      const matchesQuery = haystack.includes(query.toLowerCase())
      const matchesDept = department === 'all' || item.department === department
      const matchesYear = year === 'all' || String(item.yearOfStudy) === year
      const matchesAlloc = allocation === 'all' || item.allocationStatus === allocation
      return matchesQuery && matchesDept && matchesYear && matchesAlloc
    })
  }, [students, query, department, year, allocation])

  const pager = usePagination(filtered)

  const openCreate = () => {
    setForm(emptyForm)
    setErrors({})
    setDialog('create')
  }

  const openEdit = (row) => {
    setForm(row)
    setErrors({})
    setDialog('edit')
  }

  const save = async () => {
    const nextErrors = validateStudent(form)
    setErrors(nextErrors)
    if (hasErrors(nextErrors)) return
    setSaving(true)
    try {
      if (dialog === 'create') await studentService.create(form)
      else await studentService.update(form.id, form)
      setDialog(null)
    } finally {
      setSaving(false)
    }
  }

  const columns = [
    { key: 'id', header: 'Student ID' },
    { key: 'name', header: 'Name', render: (row) => <span className="font-medium text-navy-900">{row.name}</span> },
    { key: 'email', header: 'Email' },
    { key: 'phone', header: 'Phone' },
    { key: 'department', header: 'Department' },
    { key: 'yearOfStudy', header: 'Year' },
    { key: 'gender', header: 'Gender' },
    { key: 'allocationStatus', header: 'Allocation', render: (row) => <StatusBadge value={row.allocationStatus} /> },
    { key: 'accountStatus', header: 'Account', render: (row) => <StatusBadge value={row.accountStatus} /> },
    {
      key: 'actions',
      header: 'Actions',
      render: (row) => (
        <div className="flex gap-2" onClick={(event) => event.stopPropagation()}>
          <button type="button" className="text-sm font-medium text-brand-700" onClick={() => navigate(`/students/${row.id}`)}>
            View
          </button>
          {canMutate ? (
            <>
              <button type="button" className="text-sm font-medium text-slate-600" onClick={() => openEdit(row)}>
                Edit
              </button>
              <button type="button" className="text-sm font-medium text-red-600" onClick={() => setToDelete(row)}>
                Delete
              </button>
            </>
          ) : null}
        </div>
      ),
    },
  ]

  return (
    <div>
      <PageHeader
        title="Students"
        description="Resident directory with allocation and account status. Changes in this preview update mock state only."
        actions={
          canMutate ? (
            <button type="button" onClick={openCreate} className="rounded-lg bg-brand-600 px-3 py-2 text-sm font-semibold text-white">
              Add student
            </button>
          ) : null
        }
      />
      <div className="mb-4 flex flex-col gap-3 rounded-xl border border-slate-200 bg-white p-4 shadow-card lg:flex-row lg:items-end">
        <SearchBar value={query} onChange={setQuery} placeholder="Search by ID, name, email or phone" />
        <FilterPanel
          filters={[
            { label: 'Department', value: department, onChange: setDepartment, options: [{ value: 'all', label: 'All departments' }, ...DEPARTMENTS.map((item) => ({ value: item, label: item }))] },
            { label: 'Year', value: year, onChange: setYear, options: [{ value: 'all', label: 'All years' }, ...YEARS.map((item) => ({ value: String(item), label: `Year ${item}` }))] },
            { label: 'Allocation', value: allocation, onChange: setAllocation, options: [{ value: 'all', label: 'All statuses' }, { value: 'Allocated', label: 'Allocated' }, { value: 'Pending', label: 'Pending' }, { value: 'Waitlisted', label: 'Waitlisted' }] },
          ]}
        />
      </div>
      <DataTable
        columns={columns}
        rows={pager.pageItems}
        emptyIcon={Users}
        page={pager.page}
        totalPages={pager.totalPages}
        total={pager.total}
        onPageChange={pager.setPage}
        onRowClick={(row) => navigate(`/students/${row.id}`)}
      />

      <FormDialog
        open={Boolean(dialog)}
        title={dialog === 'create' ? 'Add student' : 'Edit student'}
        subtitle="Student records will be persisted by Spring Data JPA in the production API."
        onClose={() => setDialog(null)}
        footer={
          <div className="flex justify-end gap-3">
            <button type="button" className="rounded-lg border px-4 py-2 text-sm" onClick={() => setDialog(null)}>
              Cancel
            </button>
            <button type="button" onClick={save} disabled={saving} className="rounded-lg bg-brand-600 px-4 py-2 text-sm font-semibold text-white">
              {saving ? 'Saving…' : 'Save student'}
            </button>
          </div>
        }
      >
        <div className="grid gap-4 sm:grid-cols-2">
          <FormField label="Full name" error={errors.name}>
            <input className={inputClass} value={form.name} onChange={(event) => setForm({ ...form, name: event.target.value })} />
          </FormField>
          <FormField label="Email" error={errors.email}>
            <input className={inputClass} value={form.email} onChange={(event) => setForm({ ...form, email: event.target.value })} />
          </FormField>
          <FormField label="Phone" error={errors.phone}>
            <input className={inputClass} value={form.phone} onChange={(event) => setForm({ ...form, phone: event.target.value })} />
          </FormField>
          <FormField label="Department" error={errors.department}>
            <select className={inputClass} value={form.department} onChange={(event) => setForm({ ...form, department: event.target.value })}>
              {DEPARTMENTS.map((item) => <option key={item}>{item}</option>)}
            </select>
          </FormField>
          <FormField label="Year of study" error={errors.yearOfStudy}>
            <select className={inputClass} value={form.yearOfStudy} onChange={(event) => setForm({ ...form, yearOfStudy: Number(event.target.value) })}>
              {YEARS.map((item) => <option key={item} value={item}>{item}</option>)}
            </select>
          </FormField>
          <FormField label="Gender" error={errors.gender}>
            <select className={inputClass} value={form.gender} onChange={(event) => setForm({ ...form, gender: event.target.value })}>
              {GENDERS.map((item) => <option key={item}>{item}</option>)}
            </select>
          </FormField>
          <FormField label="Guardian">
            <input className={inputClass} value={form.guardian} onChange={(event) => setForm({ ...form, guardian: event.target.value })} />
          </FormField>
          <FormField label="Account status">
            <select className={inputClass} value={form.accountStatus} onChange={(event) => setForm({ ...form, accountStatus: event.target.value })}>
              {ACCOUNT_STATUSES.map((item) => <option key={item}>{item}</option>)}
            </select>
          </FormField>
          <div className="sm:col-span-2">
            <FormField label="Address">
              <input className={inputClass} value={form.address} onChange={(event) => setForm({ ...form, address: event.target.value })} />
            </FormField>
          </div>
        </div>
      </FormDialog>

      <ConfirmationDialog
        open={Boolean(toDelete)}
        title="Delete student"
        message={`Remove ${toDelete?.name} from the demo directory? This does not call the backend.`}
        confirmLabel="Delete"
        onClose={() => setToDelete(null)}
        onConfirm={async () => {
          setSaving(true)
          await studentService.remove(toDelete.id)
          setSaving(false)
          setToDelete(null)
        }}
        loading={saving}
      />
    </div>
  )
}
