import PageHeader from '../../components/common/PageHeader'
import BackendUnavailable from '../../components/common/BackendUnavailable'

export default function ComplaintsPage() {
  return (
    <div>
      <PageHeader title="Complaints" description="Complaint records are not yet supported by the backend." />
      <BackendUnavailable feature="Complaints" />
    </div>
  )
}
