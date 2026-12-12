import PageHeader from '../../components/common/PageHeader'
import BackendUnavailable from '../../components/common/BackendUnavailable'

export default function NotificationsPage() {
  return (
    <div>
      <PageHeader title="Notifications" description="The backend does not currently provide notification records." />
      <BackendUnavailable feature="Notifications" />
    </div>
  )
}
