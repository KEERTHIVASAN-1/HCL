import PageHeader from '../../components/common/PageHeader'
import BackendUnavailable from '../../components/common/BackendUnavailable'

export default function ComplaintDetailsPage() {
  return (
    <div>
      <PageHeader title="Complaint details" description="Complaint details cannot be loaded without a backend complaint API." />
      <BackendUnavailable feature="Complaints" />
    </div>
  )
}
