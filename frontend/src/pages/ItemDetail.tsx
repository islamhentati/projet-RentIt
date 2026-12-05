import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { ArrowLeft, MapPin, Pencil, Tag, UserRound } from 'lucide-react'
import { itemApi, reviewApi } from '../api/services'
import { getErrorMessage } from '../api/client'
import { useAuth } from '../context/AuthContext'
import type { Item, Review } from '../types'
import { formatMoney, ITEM_STATUS } from '../lib/format'
import { Badge, ErrorState, SafeImage, Spinner } from '../components/ui'
import { StarRating } from '../components/StarRating'
import ReviewList from '../components/ReviewList'
import BookingPanel from '../components/BookingPanel'

export default function ItemDetail() {
  const { id } = useParams()
  const { user } = useAuth()
  const [item, setItem] = useState<Item | null>(null)
  const [reviews, setReviews] = useState<Review[]>([])
  const [error, setError] = useState('')

  const load = () => {
    const itemId = Number(id)
    setError('')
    setItem(null)
    itemApi.get(itemId).then(setItem).catch((e) => setError(getErrorMessage(e, 'Cet objet est introuvable.')))
    reviewApi.byItem(itemId).then(setReviews).catch(() => setReviews([]))
  }
  useEffect(() => {
    load()
  }, [id])

  if (error) return <div className="mx-auto max-w-3xl px-4 py-16"><ErrorState message={error} onRetry={load} /></div>
  if (!item) return <Spinner />

  const status = ITEM_STATUS[item.status]

  return (
    <div className="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8">
      <Link to="/catalogue" className="mb-5 inline-flex items-center gap-1.5 text-sm font-medium text-slate-600 hover:text-coral-600">
        <ArrowLeft className="h-4 w-4" /> Retour au catalogue
      </Link>

      <div className="grid gap-10 lg:grid-cols-[1fr_380px]">
        <div>
          <div className="overflow-hidden rounded-3xl bg-slate-100 ring-1 ring-slate-200">
            <SafeImage src={item.imageUrl} alt={item.title} className="aspect-[16/10] w-full object-cover" />
          </div>

          <div className="mt-6 flex flex-wrap items-center gap-2">
            <Link to={`/catalogue?categoryId=${item.categoryId}`} className="inline-flex items-center gap-1.5 rounded-full bg-white px-3 py-1 text-sm text-slate-700 ring-1 ring-slate-200 hover:bg-slate-50">
              <Tag className="h-3.5 w-3.5" /> {item.categoryName}
            </Link>
            <Badge tone={status.tone}>{status.label}</Badge>
          </div>

          <div className="mt-3 flex flex-wrap items-start justify-between gap-3">
            <h1 className="text-3xl font-bold leading-tight tracking-tight text-slate-900">{item.title}</h1>
            {user?.id === item.ownerId && (
              <Link to={`/objets/${item.id}/modifier`} className="inline-flex h-9 items-center gap-2 rounded-xl px-3 text-sm font-semibold text-slate-700 ring-1 ring-slate-300 hover:bg-slate-50">
                <Pencil className="h-4 w-4" /> Modifier
              </Link>
            )}
          </div>

          <div className="mt-3 flex flex-wrap items-center gap-x-5 gap-y-2 text-sm text-slate-600">
            <span className="flex items-center gap-1.5"><MapPin className="h-4 w-4 text-slate-400" /> {item.location}</span>
            <span className="flex items-center gap-2">
              <StarRating value={item.averageRating} />
              <span>{item.reviewCount ? `${(item.averageRating ?? 0).toFixed(1)} · ${item.reviewCount} avis` : 'Pas encore d\'avis'}</span>
            </span>
          </div>

          <div className="mt-6 flex items-center gap-3 rounded-2xl bg-white p-4 ring-1 ring-slate-200">
            <span className="flex h-11 w-11 items-center justify-center rounded-full bg-coral-50 text-coral-600"><UserRound className="h-5 w-5" /></span>
            <div>
              <p className="text-sm text-slate-500">Proposé par</p>
              <p className="font-semibold text-slate-900">{item.ownerName}</p>
            </div>
          </div>

          <section className="mt-8">
            <h2 className="text-lg font-semibold text-slate-900">Description</h2>
            <p className="mt-2 max-w-[70ch] whitespace-pre-line leading-relaxed text-slate-600">{item.description}</p>
          </section>

          <section className="mt-8 grid max-w-md grid-cols-2 gap-4">
            <div className="rounded-2xl bg-white p-4 ring-1 ring-slate-200">
              <p className="text-sm text-slate-500">Prix par jour</p>
              <p className="mt-1 text-xl font-bold text-slate-900">{formatMoney(item.dailyPrice)}</p>
            </div>
            <div className="rounded-2xl bg-white p-4 ring-1 ring-slate-200">
              <p className="text-sm text-slate-500">Caution</p>
              <p className="mt-1 text-xl font-bold text-slate-900">{formatMoney(item.depositAmount)}</p>
            </div>
          </section>

          <section className="mt-10">
            <h2 className="mb-4 text-lg font-semibold text-slate-900">Avis des locataires</h2>
            <ReviewList reviews={reviews} />
          </section>
        </div>

        <BookingPanel item={item} />
      </div>
    </div>
  )
}
