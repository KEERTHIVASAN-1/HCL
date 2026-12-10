export default function LoadingState({ label = 'Loading records…' }) {
  return (
    <div className="flex flex-col items-center justify-center gap-3 px-6 py-16 text-sm text-slate-500">
      <span className="h-8 w-8 animate-spin rounded-full border-2 border-slate-200 border-t-brand-600" />
      {label}
    </div>
  )
}
