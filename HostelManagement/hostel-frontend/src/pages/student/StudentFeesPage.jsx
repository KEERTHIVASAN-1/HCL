import { useCallback, useEffect, useState } from 'react'
import PageHeader from '../../components/common/PageHeader'
import EmptyState from '../../components/common/EmptyState'
import ErrorState from '../../components/common/ErrorState'
import LoadingState from '../../components/common/LoadingState'
import { feeService } from '../../services/feeService'

export default function StudentFeesPage() {
  const [fees, setFees] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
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

  return (
    <div>
      <PageHeader title="My fees" description="Fee records and balances retrieved from the backend." />
      {error ? <ErrorState message={error} onRetry={retry} /> : null}
      {loading ? <LoadingState label="Loading your fee records…" /> : null}
      {!loading && !error && !fees.length ? (
        <section className="rounded-xl border border-slate-200 bg-white shadow-card">
          <EmptyState title="No fee records available" description="Your fee records will appear here when the administration adds them." />
        </section>
      ) : null}
      {!loading && !error && fees.length ? (
        <div className="overflow-x-auto rounded-xl border border-slate-200 bg-white shadow-card">
          <table className="min-w-full divide-y divide-slate-100 text-left text-sm">
            <thead className="bg-slate-50 text-xs uppercase text-slate-500">
              <tr><th className="px-4 py-3">Fee</th><th className="px-4 py-3">Due date</th><th className="px-4 py-3">Amount</th><th className="px-4 py-3">Paid</th><th className="px-4 py-3">Balance</th><th className="px-4 py-3">Status</th></tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {fees.map((fee) => (
                <tr key={fee.id}>
                  <td className="px-4 py-3 font-medium text-navy-900">{fee.title}</td>
                  <td className="px-4 py-3">{fee.dueDate}</td>
                  <td className="px-4 py-3">{formatAmount(fee.amount)}</td>
                  <td className="px-4 py-3">{formatAmount(fee.paidAmount)}</td>
                  <td className="px-4 py-3">{formatAmount(fee.balance)}</td>
                  <td className="px-4 py-3">{fee.status.replaceAll('_', ' ')}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      ) : null}
    </div>
  )
}

function formatAmount(value) {
  return Number(value || 0).toFixed(2)
}
