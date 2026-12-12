import PageHeader from '../../components/common/PageHeader'
import BackendUnavailable from '../../components/common/BackendUnavailable'

export default function StudentComplaintsPage() {
  return (
    <div>
      <PageHeader title="My complaints" description="Complaint records and submission are not yet supported by the backend." />
      <BackendUnavailable feature="Complaints" />
    </div>
  )
}
