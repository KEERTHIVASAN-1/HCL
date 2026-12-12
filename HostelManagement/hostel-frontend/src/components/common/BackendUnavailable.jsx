import { AlertCircle } from 'lucide-react'
import EmptyState from './EmptyState'

export default function BackendUnavailable({ feature }) {
  return (
    <div className="rounded-xl border border-slate-200 bg-white shadow-card">
      <EmptyState
        icon={AlertCircle}
        title={`${feature} unavailable`}
        description={`No ${feature.toLowerCase()} data is displayed because the Spring Boot API for this module has not been implemented.`}
      />
    </div>
  )
}
