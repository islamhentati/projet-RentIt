import { Link } from 'react-router-dom'
import { MapPin, Star } from 'lucide-react'
import type { Item } from '../types'
import { formatMoney, ITEM_STATUS } from '../lib/format'
import { Badge, SafeImage } from './ui'

export default function ItemCard({ item }: { item: Item }) {
  const unavailable = item.status !== 'AVAILABLE'
  return (
    <Link
      to={`/objets/${item.id}`}
      className="group flex flex-col overflow-hidden rounded-2xl bg-white ring-1 ring-slate-200 transition-shadow hover:shadow-lg focus:outline-none focus-visible:ring-2 focus-visible:ring-coral-500"
    >
      <div className="relative aspect-[4/3] overflow-hidden bg-slate-100">
        <SafeImage src={item.imageUrl} alt={item.title} className={`h-full w-full object-cover transition-transform duration-300 group-hover:scale-105 ${unavailable ? 'grayscale' : ''}`} />
        <span className="absolute left-3 top-3 rounded-full bg-white/95 px-2.5 py-1 text-xs font-medium text-slate-700 shadow-sm">{item.categoryName}</span>
        {unavailable && (
          <span className="absolute right-3 top-3"><Badge tone={ITEM_STATUS[item.status].tone}>{ITEM_STATUS[item.status].label}</Badge></span>
        )}
      </div>
      <div className="flex flex-1 flex-col p-4">
        <div className="flex items-start justify-between gap-3">
          <h3 className="line-clamp-2 text-[15px] font-semibold leading-snug text-slate-900">{item.title}</h3>
          {item.reviewCount ? (
            <span className="flex shrink-0 items-center gap-1 text-sm font-medium text-slate-700">
              <Star className="h-4 w-4 fill-amber-400 text-amber-400" />
              {(item.averageRating ?? 0).toFixed(1)}
              <span className="font-normal text-slate-400">({item.reviewCount})</span>
            </span>
          ) : (
            <span className="shrink-0 rounded-full bg-coral-50 px-2 py-0.5 text-xs font-medium text-coral-700">Nouveau</span>
          )}
        </div>
        <p className="mt-1.5 flex items-center gap-1 text-sm text-slate-500"><MapPin className="h-3.5 w-3.5" /> {item.location}</p>
        <p className="mt-auto pt-4 text-slate-900">
          <span className="text-lg font-bold">{formatMoney(item.dailyPrice)}</span>
          <span className="text-sm text-slate-500"> / jour</span>
        </p>
      </div>
    </Link>
  )
}

export function ItemCardSkeleton() {
  return (
    <div className="animate-pulse overflow-hidden rounded-2xl bg-white ring-1 ring-slate-200">
      <div className="aspect-[4/3] bg-slate-200" />
      <div className="space-y-3 p-4">
        <div className="h-4 w-3/4 rounded bg-slate-200" />
        <div className="h-3 w-1/3 rounded bg-slate-200" />
        <div className="h-5 w-1/4 rounded bg-slate-200" />
      </div>
    </div>
  )
}
