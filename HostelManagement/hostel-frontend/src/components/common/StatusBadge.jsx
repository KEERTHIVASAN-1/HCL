const styles = {
  Active: 'bg-lime-100 text-lime-800 ring-lime-200',
  Inactive: 'bg-slate-100 text-slate-600 ring-slate-200',
  Allocated: 'bg-brand-50 text-brand-700 ring-brand-100',
  Pending: 'bg-orange-50 text-orange-700 ring-orange-100',
  Waitlisted: 'bg-amber-50 text-amber-800 ring-amber-100',
  Approved: 'bg-lime-100 text-lime-800 ring-lime-200',
  Rejected: 'bg-red-100 text-red-700 ring-red-200',
  Available: 'bg-lime-100 text-lime-800 ring-lime-200',
  Occupied: 'bg-slate-100 text-slate-700 ring-slate-200',
  Maintenance: 'bg-red-100 text-red-700 ring-red-200',
  Submitted: 'bg-brand-50 text-brand-700 ring-brand-100',
  'In Progress': 'bg-orange-50 text-orange-700 ring-orange-100',
  Resolved: 'bg-lime-100 text-lime-800 ring-lime-200',
  Paid: 'bg-lime-100 text-lime-800 ring-lime-200',
  Overdue: 'bg-red-100 text-red-700 ring-red-200',
  High: 'bg-red-100 text-red-700 ring-red-200',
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
