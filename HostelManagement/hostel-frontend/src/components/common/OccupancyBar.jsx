import { occupancyPercent } from '../../utils/formatters'

export default function OccupancyBar({ occupied, capacity }) {
  const percent = occupancyPercent(occupied, capacity)
  return (
    <div className="w-28">
      <div className="mb-1 flex justify-between text-[11px] text-slate-500">
        <span>
          {occupied}/{capacity}
        </span>
        <span>{percent}%</span>
      </div>
      <div className="h-1.5 overflow-hidden rounded-full bg-slate-100">
        <div
          className={`h-full ${percent >= 100 ? 'bg-slate-700' : percent >= 70 ? 'bg-orange-500' : 'bg-emerald-500'}`}
          style={{ width: `${percent}%` }}
        />
      </div>
    </div>
  )
}
