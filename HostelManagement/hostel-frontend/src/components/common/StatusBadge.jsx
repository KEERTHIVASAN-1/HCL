const styles = {
  Active: 'bg-emerald-50 text-emerald-700 ring-emerald-100',
  Inactive: 'bg-slate-100 text-slate-600 ring-slate-200',
  Allocated: 'bg-blue-50 text-blue-700 ring-blue-100',
  Pending: 'bg-orange-50 text-orange-700 ring-orange-100',
  Waitlisted: 'bg-amber-50 text-amber-800 ring-amber-100',
  Approved: 'bg-emerald-50 text-emerald-700 ring-emerald-100',
  Rejected: 'bg-red-50 text-red-700 ring-red-100',
  Available: 'bg-emerald-50 text-emerald-700 ring-emerald-100',
  Occupied: 'bg-slate-100 text-slate-700 ring-slate-200',
  Maintenance: 'bg-red-50 text-red-700 ring-red-100',
  Submitted: 'bg-blue-50 text-blue-700 ring-blue-100',
  'In Progress': 'bg-orange-50 text-orange-700 ring-orange-100',
  Resolved: 'bg-emerald-50 text-emerald-700 ring-emerald-100',
  Paid: 'bg-emerald-50 text-emerald-700 ring-emerald-100',
  Overdue: 'bg-red-50 text-red-700 ring-red-100',
  High: 'bg-red-50 text-red-700 ring-red-100',
  Medium: 'bg-orange-50 text-orange-700 ring-orange-100',
  Low: 'bg-slate-100 text-slate-600 ring-slate-200',
}

export default function StatusBadge({ value }) {
  const style = styles[value] || 'bg-slate-100 text-slate-600 ring-slate-200'
  return (
    <span className={`inline-flex items-center rounded-full px-2.5 py-1 text-xs font-semibold ring-1 ring-inset ${style}`}>
      {value || '—'}
    </span>
  )
}
