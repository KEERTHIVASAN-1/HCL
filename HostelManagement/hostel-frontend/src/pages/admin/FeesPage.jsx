import PageHeader from '../../components/common/PageHeader'
import BackendUnavailable from '../../components/common/BackendUnavailable'

export default function FeesPage() {
  return (
    <div>
      <PageHeader title="Fees" description="Fee ledgers and payments are not yet supported by the backend." />
      <BackendUnavailable feature="Fees" />
    </div>
  )
}
