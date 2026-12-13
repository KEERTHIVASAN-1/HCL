import { useCallback, useEffect, useState } from 'react'
import PageHeader from '../../components/common/PageHeader'
import EmptyState from '../../components/common/EmptyState'
import ErrorState from '../../components/common/ErrorState'
import LoadingState from '../../components/common/LoadingState'
import FormField, { inputClass } from '../../components/forms/FormField'
import { useAppData } from '../../context/AppDataContext'
import { feeService } from '../../services/feeService'

export default function FeesPage() {
  const { students, resources, refresh } = useAppData()
  const [fees, setFees] = useState([])
  const [studentId, setStudentId] = useState('')
  const [title, setTitle] = useState('')
  const [amount, setAmount] = useState('')
  const [dueDate, setDueDate] = useState('')
  const [payments, setPayments] = useState({})
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')
  const [actionError, setActionError] = useState('')
  const [message, setMessage] = useState('')
  const [requestVersion, setRequestVersion] = useState(0)

  const loadFees = useCallback(async () => {
    try {
      const records = await feeService.getAll()
      if (!Array.isArray(records)) throw new Error('The backend returned an invalid fee response.')
      setFees(records)
    } catch (requestError) {
      setError(requestError.message)
    } finally {
      setLoading(false)
    }
  }, [])

  const retry = () => {
    setLoading(true)
    setError('')
    setRequestVersion((value) => value + 1)
  }

  useEffect(() => {
    loadFees()
  }, [loadFees, requestVersion])

  const createFee = async (event) => {
    event.preventDefault()
    setSaving(true)
    setActionError('')
    setMessage('')
    try {
      await feeService.create({
        studentId: Number(studentId),
        title,
        amount: Number(amount),
        dueDate,
      })
      setTitle('')
      setAmount('')
      setDueDate('')
      setMessage('Fee record created.')
      setLoading(true)
      setRequestVersion((value) => value + 1)
    } catch (requestError) {
      setActionError(requestError.message)
    } finally {
      setSaving(false)
    }
  }

  const recordPayment = async (feeId) => {
    const payment = payments[feeId] || {}
    setSaving(true)
    setActionError('')
    setMessage('')
    try {
      await feeService.recordPayment(feeId, {
        amount: Number(payment.amount),
        method: payment.method || 'CASH',
        reference: payment.reference || null,
      })
      setPayments((current) => ({ ...current, [feeId]: {} }))
      setMessage('Offline payment record saved.')
      setLoading(true)
      setRequestVersion((value) => value + 1)
    } catch (requestError) {
      setActionError(requestError.message)
    } finally {
      setSaving(false)
    }
  }

  const setPaymentField = (feeId, field, value) => {
    setPayments((current) => ({
      ...current,
      [feeId]: { ...current[feeId], [field]: value },
    }))
  }

  return (
    <div>
      <PageHeader title="Fees" description="Create fee records and record manually verified offline payments." />
      {resources.students.error ? <ErrorState message={resources.students.error} onRetry={refresh.students} /> : null}
      {actionError ? <div className="mb-4"><ErrorState message={actionError} /></div> : null}
      {message ? <p className="mb-4 rounded-lg bg-emerald-50 px-3 py-2 text-sm text-emerald-800">{message}</p> : null}
      <form onSubmit={createFee} className="mb-6 grid max-w-4xl gap-4 rounded-xl border border-slate-200 bg-white p-5 shadow-card sm:grid-cols-2">
        <FormField label="Student">
          <select className={inputClass} value={studentId} onChange={(event) => setStudentId(event.target.value)} required>
            <option value="">Select a student</option>
            {students.map((student) => <option key={student.id} value={student.id}>{student.studentNumber} · {student.name}</option>)}
          </select>
        </FormField>
        <FormField label="Fee title">
          <input className={inputClass} value={title} onChange={(event) => setTitle(event.target.value)} maxLength={120} required />
        </FormField>
        <FormField label="Amount">
          <input className={inputClass} type="number" min="0.01" step="0.01" value={amount} onChange={(event) => setAmount(event.target.value)} required />
        </FormField>
        <FormField label="Due date">
          <input className={inputClass} type="date" value={dueDate} onChange={(event) => setDueDate(event.target.value)} required />
        </FormField>
        <button type="submit" disabled={saving || resources.students.loading || !students.length} className="w-fit rounded-lg bg-brand-600 px-4 py-2 text-sm font-semibold text-white disabled:opacity-60">
          {saving ? 'Saving…' : 'Create fee record'}
        </button>
      </form>

      {error ? <ErrorState message={error} onRetry={retry} /> : null}
      {loading ? <LoadingState label="Loading fee records…" /> : null}
      {!loading && !error && !fees.length ? (
        <section className="rounded-xl border border-slate-200 bg-white shadow-card">
          <EmptyState title="No fee records available" description="Create a fee record for a student to start the fee ledger." />
        </section>
      ) : null}
      {!loading && !error && fees.length ? (
        <div className="space-y-4">
          {fees.map((fee) => (
            <article key={fee.id} className="rounded-xl border border-slate-200 bg-white p-5 shadow-card">
              <div className="flex flex-wrap justify-between gap-3">
                <div>
                  <h2 className="font-semibold text-navy-900">{fee.title}</h2>
                  <p className="mt-1 text-sm text-slate-500">{fee.studentName} · {fee.studentNumber} · Due {fee.dueDate}</p>
                </div>
                <div className="text-right text-sm">
                  <p>{formatAmount(fee.paidAmount)} paid / {formatAmount(fee.amount)}</p>
                  <p className="font-semibold text-navy-900">{formatAmount(fee.balance)} balance · {fee.status.replaceAll('_', ' ')}</p>
                </div>
              </div>
              {Number(fee.balance) > 0 ? (
                <div className="mt-4 grid items-end gap-3 sm:grid-cols-4">
                  <FormField label="Offline amount">
                    <input className={inputClass} type="number" min="0.01" max={fee.balance} step="0.01" value={payments[fee.id]?.amount || ''} onChange={(event) => setPaymentField(fee.id, 'amount', event.target.value)} />
                  </FormField>
                  <FormField label="Method">
                    <select className={inputClass} value={payments[fee.id]?.method || 'CASH'} onChange={(event) => setPaymentField(fee.id, 'method', event.target.value)}>
                      <option value="CASH">Cash</option><option value="BANK_TRANSFER">Bank transfer</option><option value="CHEQUE">Cheque</option><option value="OTHER">Other</option>
                    </select>
                  </FormField>
                  <FormField label="Receipt/reference">
                    <input className={inputClass} maxLength={100} value={payments[fee.id]?.reference || ''} onChange={(event) => setPaymentField(fee.id, 'reference', event.target.value)} />
                  </FormField>
                  <button type="button" disabled={saving || !payments[fee.id]?.amount} onClick={() => recordPayment(fee.id)} className="rounded-lg border border-slate-200 px-4 py-2.5 text-sm font-semibold text-navy-900 disabled:opacity-50">
                    Record offline payment
                  </button>
                </div>
              ) : null}
              {fee.payments?.length ? (
                <p className="mt-3 text-xs text-slate-500">
                  Payments: {fee.payments.map((payment) => `${payment.method} ${formatAmount(payment.amount)}${payment.reference ? ` (${payment.reference})` : ''}`).join(' · ')}
                </p>
              ) : null}
            </article>
          ))}
        </div>
      ) : null}
    </div>
  )
}

function formatAmount(value) {
  return Number(value || 0).toFixed(2)
}
