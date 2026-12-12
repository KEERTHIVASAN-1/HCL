import PageHeader from '../../components/common/PageHeader'
import BackendUnavailable from '../../components/common/BackendUnavailable'

export default function ApplicationsPage() {
  return (
    <div>
      <PageHeader title="Accommodation applications" description="Application records are not yet supported by the backend." />
      <BackendUnavailable feature="Applications" />
    </div>
  )
}
