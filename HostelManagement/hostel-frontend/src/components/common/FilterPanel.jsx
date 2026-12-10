export default function FilterPanel({ filters }) {
  return (
    <div className="flex flex-wrap gap-3">
      {filters.map((filter) => (
        <label key={filter.label} className="min-w-[150px]">
          <span className="mb-1 block text-xs font-medium text-slate-500">{filter.label}</span>
          <select
            value={filter.value}
            onChange={(event) => filter.onChange(event.target.value)}
            className="w-full rounded-lg border border-slate-200 bg-white px-3 py-2.5 text-sm outline-none transition focus:border-brand-500 focus:ring-2 focus:ring-brand-100"
          >
            {filter.options.map((option) => (
              <option key={option.value} value={option.value}>
                {option.label}
              </option>
            ))}
          </select>
        </label>
      ))}
    </div>
  )
}
