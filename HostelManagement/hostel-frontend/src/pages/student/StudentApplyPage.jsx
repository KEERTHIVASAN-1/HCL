import PageHeader from '../../components/common/PageHeader'
import BackendUnavailable from '../../components/common/BackendUnavailable'

export default function StudentApplyPage() {
  return (
    <div>
      <PageHeader title="Apply for accommodation" description="Accommodation applications are not yet supported by the backend." />
      <BackendUnavailable feature="Applications" />
    </div>
  )
}
