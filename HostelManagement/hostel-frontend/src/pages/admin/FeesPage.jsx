import { useMemo, useState } from 'react'
import { Receipt } from 'lucide-react'
import PageHeader from '../../components/common/PageHeader'
import SearchBar from '../../components/common/SearchBar'
import FilterPanel from '../../components/common/FilterPanel'
import DataTable from '../../components/tables/DataTable'
import StatusBadge from '../../components/common/StatusBadge'
import StatCard from '../../components/common/StatCard'
import FormDialog from '../../components/common/FormDialog'
import FormField, { inputClass } from '../../components/forms/FormField'
import { useAppData } from '../../context/AppDataContext'
import { usePagination } from '../../hooks/usePagination'
import { feeService } from '../../services/feeService'
import { FEE_STATUSES } from '../../utils/constants'
import { formatCurrency, formatDate } from '../../utils/formatters'

export default function FeesPage() {
  const { fees, students, studentMap } = useAppData()
  const [query, setQuery] = useState('')
  const [status, setStatus] = useState('all')
  const [paymentTarget, setPaymentTarget] = useState(null)
  const [createOpen, setCreateOpen] = useState(false)
  const [method, setMethod] = useState('UPI')
  const [form, setForm] = useState({ studentId: students[0]?.id || '', amount: 8500, dueDate: '2026-01-05', status: 'Pending' })
  const [saving, setSaving] = useState(false)

  const filtered = useMemo(() => {
    return fees.filter((item) => {
      const student = studentMap[item.studentId]
      const haystack = `${item.studentId} ${student?.name || ''} ${item.roomId}`.toLowerCase()
      return haystack.includes(query.toLowerCase()) && (status === 'all' || item.status === status)
    })
  }, [fees, query, status, studentMap])
  const pager = usePagination(filtered)

  const collected = fees.filter((item) => item.status === 'Paid').reduce((sum, item) => sum + item.amount, 0)
  const pending = fees.filter((item) => item.status === 'Pending').reduce((sum, item) => sum + item.amount, 0)
  const overdue = fees.filter((item) => item.status === 'Overdue').reduce((sum, item) => sum + item.amount, 0)

  return (
    <div>
      <PageHeader
        title="Fees"
        description="Hostel fee ledgers for the current term. No payment gateway is connected in this frontend preview."
        actions={<button type="button" onClick={() => setCreateOpen(true)} className="rounded-lg bg-brand-600 px-3 py-2 text-sm font-semibold text-white">Record fee</button>}
      />
      <div className="mb-4 grid gap-4 sm:grid-cols-3">
        <StatCard label="Collected" value={formatCurrency(collected)} tone="green" icon={Receipt} />
        <StatCard label="Pending" value={formatCurrency(pending)} tone="orange" icon={Receipt} />
        <StatCard label="Overdue" value={formatCurrency(overdue)} tone="red" icon={Receipt} />
      </div>
      <div className="mb-4 flex flex-col gap-3 rounded-xl border border-slate-200 bg-white p-4 shadow-card lg:flex-row lg:items-end">
        <SearchBar value={query} onChange={setQuery} placeholder="Search student or room" />
        <FilterPanel
          filters={[{ label: 'Status', value: status, onChange: setStatus, options: [{ value: 'all', label: 'All statuses' }, ...FEE_STATUSES.map((item) => ({ value: item, label: item }))] }]}
        />
      </div>
      <DataTable
        emptyIcon={Receipt}
        columns={[
          { key: 'studentId', header: 'Student ID' },
          { key: 'name', header: 'Student', render: (row) => studentMap[row.studentId]?.name },
          { key: 'roomId', header: 'Room' },
          { key: 'amount', header: 'Amount', render: (row) => formatCurrency(row.amount) },
          { key: 'dueDate', header: 'Due date', render: (row) => formatDate(row.dueDate) },
          { key: 'paymentDate', header: 'Payment date', render: (row) => formatDate(row.paymentDate) },
          { key: 'status', header: 'Status', render: (row) => <StatusBadge value={row.status} /> },
          {
            key: 'actions',
            header: 'Actions',
            render: (row) =>
              row.status === 'Paid' ? (
                <span className="text-xs text-slate-400">{row.method}</span>
              ) : (
                <button type="button" className="text-sm font-medium text-brand-700" onClick={(event) => { event.stopPropagation(); setPaymentTarget(row) }}>
                  Record payment
                </button>
              ),
          },
        ]}
        rows={pager.pageItems}
        page={pager.page}
        totalPages={pager.totalPages}
        total={pager.total}
        onPageChange={pager.setPage}
      />

      <FormDialog
        open={Boolean(paymentTarget)}
        title="Record payment"
        subtitle="Marks the fee as paid in mock state. No gateway is used."
        onClose={() => setPaymentTarget(null)}
        footer={
          <div className="flex justify-end gap-3">
            <button type="button" className="rounded-lg border px-4 py-2 text-sm" onClick={() => setPaymentTarget(null)}>Cancel</button>
            <button
              type="button"
              disabled={saving}
              className="rounded-lg bg-emerald-600 px-4 py-2 text-sm font-semibold text-white"
              onClick={async () => {
                setSaving(true)
                await feeService.recordPayment(paymentTarget.id, { method })
                setSaving(false)
                setPaymentTarget(null)
              }}
            >
              {saving ? 'Saving…' : 'Mark as paid'}
            </button>
          </div>
        }
      >
        <FormField label="Payment method">
          <select className={inputClass} value={method} onChange={(event) => setMethod(event.target.value)}>
            <option>UPI</option>
            <option>Net banking</option>
            <option>Card</option>
            <option>Cash</option>
          </select>
        </FormField>
      </FormDialog>

      <FormDialog
        open={createOpen}
        title="Create fee record"
        onClose={() => setCreateOpen(false)}
        footer={
          <div className="flex justify-end gap-3">
            <button type="button" className="rounded-lg border px-4 py-2 text-sm" onClick={() => setCreateOpen(false)}>Cancel</button>
            <button
              type="button"
              disabled={saving}
              className="rounded-lg bg-brand-600 px-4 py-2 text-sm font-semibold text-white"
              onClick={async () => {
                setSaving(true)
                const student = studentMap[form.studentId]
                await feeService.create({ ...form, roomId: student?.roomId || 'Unassigned', amount: Number(form.amount) })
                setSaving(false)
                setCreateOpen(false)
              }}
            >
              Save fee
            </button>
          </div>
        }
      >
        <div className="grid gap-4">
          <FormField label="Student">
            <select className={inputClass} value={form.studentId} onChange={(event) => setForm({ ...form, studentId: event.target.value })}>
              {students.map((item) => <option key={item.id} value={item.id}>{item.name} ({item.id})</option>)}
            </select>
          </FormField>
          <FormField label="Amount">
            <input type="number" className={inputClass} value={form.amount} onChange={(event) => setForm({ ...form, amount: event.target.value })} />
          </FormField>
          <FormField label="Due date">
            <input type="date" className={inputClass} value={form.dueDate} onChange={(event) => setForm({ ...form, dueDate: event.target.value })} />
          </FormField>
        </div>
      </FormDialog>
    </div>
  )
}
