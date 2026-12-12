import PageHeader from '../../components/common/PageHeader'
import BackendUnavailable from '../../components/common/BackendUnavailable'

export default function AllocationsPage() {
  return (
    <div>
      <PageHeader title="Room allocations" description="Current student-to-room assignments are available on student and room records. Allocation history is not supported." />
      <BackendUnavailable feature="Allocation history" />
    </div>
  )
}
