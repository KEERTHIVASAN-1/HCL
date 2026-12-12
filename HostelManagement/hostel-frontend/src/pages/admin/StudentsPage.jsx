import { useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Users } from 'lucide-react'
import PageHeader from '../../components/common/PageHeader'
import SearchBar from '../../components/common/SearchBar'
import FilterPanel from '../../components/common/FilterPanel'
import DataTable from '../../components/tables/DataTable'
import FormDialog from '../../components/common/FormDialog'
import ConfirmationDialog from '../../components/common/ConfirmationDialog'
import ErrorState from '../../components/common/ErrorState'
import FormField, { inputClass } from '../../components/forms/FormField'
import { useAppData } from '../../context/AppDataContext'
import { useAuth } from '../../context/AuthContext'
import { usePagination } from '../../hooks/usePagination'
import { studentService } from '../../services/studentService'
import { DEPARTMENTS, YEARS } from '../../utils/constants'
import { hasErrors, validateStudent } from '../../utils/validators'

const emptyForm = {
  studentNumber: '',
  name: '',
  email: '',
  phone: '',
  department: 'CSE',
  yearOfStudy: 1,
}

export default function StudentsPage() {
  const { students, resources, refresh } = useAppData()
  const { user } = useAuth()
  const navigate = useNavigate()
  const canMutate = user?.role === 'ADMIN'
  const [query, setQuery] = useState('')
  const [department, setDepartment] = useState('all')
  const [year, setYear] = useState('all')
  const [dialog, setDialog] = useState(null)
  const [form, setForm] = useState(emptyForm)
  const [errors, setErrors] = useState({})
  const [saving, setSaving] = useState(false)
  const [toDelete, setToDelete] = useState(null)
  const [serverError, setServerError] = useState('')

  const filtered = useMemo(() => {
    return students.filter((item) => {
      const haystack = `${item.studentNumber} ${item.name} ${item.email} ${item.phone}`.toLowerCase()
      const matchesQuery = haystack.includes(query.toLowerCase())
      const matchesDept = department === 'all' || item.department === department
      const matchesYear = year === 'all' || String(item.yearOfStudy) === year
      return matchesQuery && matchesDept && matchesYear
    })
  }, [students, query, department, year])

  const pager = usePagination(filtered)

  const openCreate = () => {
    setForm(emptyForm)
    setErrors({})
    setServerError('')
    setDialog('create')
  }

  const openEdit = (row) => {
    setForm(row)
    setErrors({})
    setServerError('')
    setDialog('edit')
  }

  const save = async () => {
    const nextErrors = validateStudent(form)
    setErrors(nextErrors)
    if (hasErrors(nextErrors)) return
    setSaving(true)
    setServerError('')
    try {
      const payload = {
        studentNumber: form.studentNumber.trim(),
        name: form.name.trim(),
        email: form.email.trim(),
        phone: form.phone.trim() || null,
        department: form.department,
        yearOfStudy: Number(form.yearOfStudy),
        roomId: form.roomId ? Number(form.roomId) : null,
      }
      if (dialog === 'create') await studentService.create(payload)
      else await studentService.update(form.id, payload)
      setDialog(null)
      await refresh.students()
    } catch (error) {
      setServerError(error.message)
    } finally {
      setSaving(false)
    }
  }

  const removeStudent = async () => {
    setSaving(true)
    setServerError('')
    try {
      await studentService.remove(toDelete.id)
      setToDelete(null)
      await refresh.students()
    } catch (error) {
      setServerError(error.message)
    } finally {
      setSaving(false)
    }
  }

  const columns = [
    { key: 'studentNumber', header: 'Student ID' },
    { key: 'name', header: 'Name', render: (row) => <span className="font-medium text-navy-900">{row.name}</span> },
    { key: 'email', header: 'Email' },
    { key: 'phone', header: 'Phone' },
    { key: 'department', header: 'Department' },
    { key: 'yearOfStudy', header: 'Year' },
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
        description="Resident records retrieved from the Spring Boot API."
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
          ]}
        />
      </div>
      {serverError ? <ErrorState message={serverError} /> : null}
      {resources.students.error ? (
        <ErrorState message={resources.students.error} onRetry={refresh.students} />
      ) : (
        <DataTable
          columns={columns}
          rows={pager.pageItems}
          loading={resources.students.loading}
          emptyTitle={students.length ? 'No matching students.' : 'No students registered yet.'}
          emptyDescription={students.length ? 'Try adjusting search or filters.' : 'Student records will appear here after they are created.'}
          emptyIcon={Users}
          page={pager.page}
          totalPages={pager.totalPages}
          total={pager.total}
          onPageChange={pager.setPage}
          onRowClick={(row) => navigate(`/students/${row.id}`)}
        />
      )}

      <FormDialog
        open={Boolean(dialog)}
        title={dialog === 'create' ? 'Add student' : 'Edit student'}
        subtitle="Student records are saved by the Spring Boot API."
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
          <FormField label="Student number" error={errors.studentNumber}>
            <input className={inputClass} value={form.studentNumber || ''} onChange={(event) => setForm({ ...form, studentNumber: event.target.value })} />
          </FormField>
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
        </div>
      </FormDialog>

      <ConfirmationDialog
        open={Boolean(toDelete)}
        title="Delete student"
        message={`Permanently delete ${toDelete?.name} from the student records?`}
        confirmLabel="Delete"
        onClose={() => setToDelete(null)}
        onConfirm={removeStudent}
        loading={saving}
      />
    </div>
  )
}
