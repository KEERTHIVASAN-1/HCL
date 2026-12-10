import PageHeader from '../../components/common/PageHeader'
import { useAuth } from '../../context/AuthContext'
import { API_BASE_URL, USE_MOCK } from '../../services/api'

export default function SettingsPage() {
  const { user, isDemo } = useAuth()

  return (
    <div>
      <PageHeader title="Settings" description="Workspace and integration details for the HostelHub frontend." />
      <div className="grid gap-4 lg:grid-cols-2">
        <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-card">
          <h2 className="text-sm font-semibold text-navy-900">Signed-in profile</h2>
          <dl className="mt-4 space-y-3 text-sm">
            <Row label="Name" value={user.name} />
            <Row label="Email" value={user.email} />
            <Row label="Role" value={user.role} />
            <Row label="Title" value={user.title} />
          </dl>
        </section>
        <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-card">
          <h2 className="text-sm font-semibold text-navy-900">Backend integration</h2>
          <dl className="mt-4 space-y-3 text-sm">
            <Row label="API base URL" value={API_BASE_URL} />
            <Row label="Mock mode" value={USE_MOCK ? 'Enabled (demo data)' : 'Disabled (live API)'} />
            <Row label="Session type" value={isDemo ? 'Demo preview token' : 'Backend JWT'} />
          </dl>
          <p className="mt-4 text-sm text-slate-500">
            Set <code className="rounded bg-slate-100 px-1">VITE_USE_MOCK=false</code> after the Spring Boot API is available. Service methods in <code className="rounded bg-slate-100 px-1">src/services</code> already contain the intended REST paths.
          </p>
        </section>
      </div>
    </div>
  )
}

function Row({ label, value }) {
  return (
    <div className="flex items-center justify-between gap-3 border-b border-slate-100 pb-2">
      <dt className="text-slate-500">{label}</dt>
      <dd className="font-medium text-navy-900">{value}</dd>
    </div>
  )
}
