import PageHeader from '../../components/common/PageHeader'
import StatusBadge from '../../components/common/StatusBadge'
import { useAuth } from '../../context/AuthContext'
import { useAppData } from '../../context/AppDataContext'
import { formatCurrency, formatDate } from '../../utils/formatters'

export default function StudentFeesPage() {
  const { user } = useAuth()
  const { fees } = useAppData()
  const mine = fees.filter((item) => item.studentId === user.studentId)

  return (
    <div>
      <PageHeader title="My fees" description="Hostel fee invoices for your room. Online payment is not enabled in this preview." />
      <div className="overflow-hidden rounded-xl border border-slate-200 bg-white shadow-card">
        <table className="min-w-full text-left text-sm">
          <thead className="bg-slate-50 text-xs uppercase text-slate-500">
            <tr>
              <th className="px-4 py-3">Invoice</th>
              <th className="px-4 py-3">Room</th>
              <th className="px-4 py-3">Amount</th>
              <th className="px-4 py-3">Due date</th>
              <th className="px-4 py-3">Paid on</th>
              <th className="px-4 py-3">Status</th>
            </tr>
          </thead>
          <tbody>
            {mine.map((item) => (
              <tr key={item.id} className="border-t border-slate-100">
                <td className="px-4 py-3">{item.id}</td>
                <td className="px-4 py-3">{item.roomId}</td>
                <td className="px-4 py-3">{formatCurrency(item.amount)}</td>
                <td className="px-4 py-3">{formatDate(item.dueDate)}</td>
                <td className="px-4 py-3">{formatDate(item.paymentDate)}</td>
                <td className="px-4 py-3"><StatusBadge value={item.status} /></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}
