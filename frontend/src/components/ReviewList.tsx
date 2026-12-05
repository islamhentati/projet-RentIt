import { MessageSquareText } from 'lucide-react'
import type { Review } from '../types'
import { formatDate, initials } from '../lib/format'
import { StarRating } from './StarRating'

export default function ReviewList({ reviews }: { reviews: Review[] }) {
  if (reviews.length === 0) {
    return (
      <div className="flex items-center gap-3 rounded-xl bg-slate-50 p-4 text-sm text-slate-500">
        <MessageSquareText className="h-5 w-5 text-slate-400" /> Aucun avis pour le moment.
      </div>
    )
  }
  return (
    <ul className="space-y-5">
      {reviews.map((r) => (
        <li key={r.id} className="flex gap-3">
          <span className="flex h-10 w-10 shrink-0 items-center justify-center rounded-full bg-slate-200 text-sm font-semibold text-slate-600">{initials(r.reviewerName)}</span>
          <div className="min-w-0">
            <div className="flex flex-wrap items-center gap-x-3 gap-y-1">
              <p className="text-sm font-semibold text-slate-900">{r.reviewerName}</p>
              <StarRating value={r.rating} />
              <span className="text-xs text-slate-400">{formatDate(r.createdAt)}</span>
            </div>
            {r.comment && <p className="mt-1 text-sm leading-relaxed text-slate-600">{r.comment}</p>}
          </div>
        </li>
      ))}
    </ul>
  )
}
