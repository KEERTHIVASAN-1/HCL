import PageHeader from '../../components/common/PageHeader'
import BackendUnavailable from '../../components/common/BackendUnavailable'

export default function StudentFeesPage() {
  return (
    <div>
      <PageHeader title="My fees" description="Fee records are not yet supported by the backend." />
      <BackendUnavailable feature="Fees" />
    </div>
  )
}
