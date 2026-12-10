import { useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { MessageSquareWarning } from 'lucide-react'
import PageHeader from '../../components/common/PageHeader'
import SearchBar from '../../components/common/SearchBar'
import FilterPanel from '../../components/common/FilterPanel'
import DataTable from '../../components/tables/DataTable'
import StatusBadge from '../../components/common/StatusBadge'
import { useAppData } from '../../context/AppDataContext'
import { usePagination } from '../../hooks/usePagination'
import { COMPLAINT_CATEGORIES, COMPLAINT_STATUSES } from '../../utils/constants'
import { formatDate } from '../../utils/formatters'

export default function ComplaintsPage() {
  const { complaints, studentMap } = useAppData()
  const navigate = useNavigate()
  const [query, setQuery] = useState('')
  const [category, setCategory] = useState('all')
  const [status, setStatus] = useState('all')

  const filtered = useMemo(() => {
    return complaints.filter((item) => {
      const student = studentMap[item.studentId]
      const haystack = `${item.id} ${item.studentId} ${student?.name || ''} ${item.description}`.toLowerCase()
      return haystack.includes(query.toLowerCase()) && (category === 'all' || item.category === category) && (status === 'all' || item.status === status)
    })
  }, [complaints, query, category, status, studentMap])
  const pager = usePagination(filtered)

  return (
    <div>
      <PageHeader title="Complaints" description="Track maintenance and resident issues assigned to the warden team." />
      <div className="mb-4 flex flex-col gap-3 rounded-xl border border-slate-200 bg-white p-4 shadow-card lg:flex-row lg:items-end">
        <SearchBar value={query} onChange={setQuery} placeholder="Search complaints" />
        <FilterPanel
          filters={[
            { label: 'Category', value: category, onChange: setCategory, options: [{ value: 'all', label: 'All categories' }, ...COMPLAINT_CATEGORIES.map((item) => ({ value: item, label: item }))] },
            { label: 'Status', value: status, onChange: setStatus, options: [{ value: 'all', label: 'All statuses' }, ...COMPLAINT_STATUSES.map((item) => ({ value: item, label: item }))] },
          ]}
        />
      </div>
      <DataTable
        emptyIcon={MessageSquareWarning}
        columns={[
          { key: 'id', header: 'Complaint ID' },
          { key: 'student', header: 'Student', render: (row) => studentMap[row.studentId]?.name || row.studentId },
          { key: 'category', header: 'Category' },
          { key: 'description', header: 'Description', render: (row) => <span className="block max-w-xs truncate">{row.description}</span> },
          { key: 'submittedOn', header: 'Submitted', render: (row) => formatDate(row.submittedOn) },
          { key: 'priority', header: 'Priority', render: (row) => <StatusBadge value={row.priority} /> },
          { key: 'assignedWarden', header: 'Assigned warden' },
          { key: 'status', header: 'Status', render: (row) => <StatusBadge value={row.status} /> },
        ]}
        rows={pager.pageItems}
        page={pager.page}
        totalPages={pager.totalPages}
        total={pager.total}
        onPageChange={pager.setPage}
        onRowClick={(row) => navigate(`/complaints/${row.id}`)}
      />
    </div>
  )
}
