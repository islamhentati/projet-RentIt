import { useCallback, useEffect, useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import { CalendarCheck, CheckCircle2, Inbox, Package, Pencil, PlusCircle, RotateCcw, Star, Trash2, XCircle } from 'lucide-react'
import { itemApi, rentalApi, reviewApi } from '../api/services'
import { getErrorMessage } from '../api/client'
import { useToast } from '../context/ToastContext'
import type { Item, Rental } from '../types'
import { DEPOSIT_STATUS, formatDate, formatMoney, ITEM_STATUS, RENTAL_STATUS, todayISO } from '../lib/format'
import { Badge, Button, EmptyState, ErrorState, Field, inputClass, Modal, SafeImage, Spinner } from '../components/ui'
import { StarInput } from '../components/StarRating'

type Tab = 'locations' | 'demandes' | 'objets'

const TABS: { id: Tab; label: string; icon: typeof Package }[] = [
  { id: 'locations', label: 'Mes locations', icon: CalendarCheck },
  { id: 'demandes', label: 'Demandes reçues', icon: Inbox },
  { id: 'objets', label: 'Mes objets', icon: Package }
]

export default function Dashboard() {
  const [params, setParams] = useSearchParams()
  const tab = (TABS.find((t) => t.id === params.get('onglet'))?.id ?? 'locations') as Tab

  return (
    <div className="mx-auto max-w-5xl px-4 py-8 sm:px-6 lg:px-8">
      <div className="mb-6 flex flex-wrap items-center justify-between gap-3">
        <h1 className="text-3xl font-bold tracking-tight text-slate-900">Tableau de bord</h1>
        <Link to="/objets/nouveau" className="inline-flex h-10 items-center gap-2 rounded-xl bg-coral-500 px-4 text-sm font-semibold text-white hover:bg-coral-600">
          <PlusCircle className="h-4 w-4" /> Publier un objet
        </Link>
      </div>

      <div role="tablist" className="mb-6 flex gap-1 overflow-x-auto border-b border-slate-200">
        {TABS.map((t) => (
          <button
            key={t.id}
            role="tab"
            aria-selected={tab === t.id}
            onClick={() => setParams({ onglet: t.id }, { replace: true })}
            className={`-mb-px flex shrink-0 items-center gap-2 border-b-2 px-4 py-3 text-sm font-medium transition-colors ${tab === t.id ? 'border-coral-500 text-coral-600' : 'border-transparent text-slate-600 hover:text-slate-900'}`}
          >
            <t.icon className="h-4 w-4" /> {t.label}
          </button>
        ))}
      </div>

      {tab === 'locations' && <RentalsTab mode="renter" />}
      {tab === 'demandes' && <RentalsTab mode="owner" />}
      {tab === 'objets' && <ItemsTab />}
    </div>
  )
}

function RentalsTab({ mode }: { mode: 'renter' | 'owner' }) {
  const toast = useToast()
  const [rentals, setRentals] = useState<Rental[] | null>(null)
  const [error, setError] = useState('')
  const [busyId, setBusyId] = useState<number | null>(null)
  const [returning, setReturning] = useState<Rental | null>(null)
  const [reviewing, setReviewing] = useState<Rental | null>(null)

  const load = useCallback(() => {
    setError('')
    setRentals(null)
    ;(mode === 'renter' ? rentalApi.mine() : rentalApi.ownerRequests())
      .then(setRentals)
      .catch((e) => setError(getErrorMessage(e)))
  }, [mode])
  useEffect(() => {
    load()
  }, [load])

  const act = async (r: Rental, fn: (id: number) => Promise<Rental>, okMsg: string) => {
    setBusyId(r.id)
    try {
      const updated = await fn(r.id)
      setRentals((list) => list?.map((x) => (x.id === updated.id ? updated : x)) ?? null)
      toast.success(okMsg)
    } catch (e) {
      toast.error(getErrorMessage(e))
    } finally {
      setBusyId(null)
    }
  }

  if (error) return <ErrorState message={error} onRetry={load} />
  if (!rentals) return <Spinner />
  if (rentals.length === 0) {
    return mode === 'renter' ? (
      <EmptyState icon={CalendarCheck} title="Aucune location pour l'instant" text="Parcourez le catalogue et réservez votre premier objet." action={<Link to="/catalogue" className="inline-flex h-10 items-center rounded-xl bg-coral-500 px-4 text-sm font-semibold text-white hover:bg-coral-600">Parcourir le catalogue</Link>} />
    ) : (
      <EmptyState icon={Inbox} title="Aucune demande reçue" text="Les demandes de location sur vos objets apparaîtront ici." />
    )
  }

  return (
    <>
      <ul className="space-y-4">
        {rentals.map((r) => {
          const st = RENTAL_STATUS[r.status]
          const busy = busyId === r.id
          return (
            <li key={r.id} className="flex flex-col gap-4 rounded-2xl bg-white p-4 ring-1 ring-slate-200 sm:flex-row">
              <Link to={`/objets/${r.itemId}`} className="block h-32 w-full shrink-0 overflow-hidden rounded-xl bg-slate-100 sm:w-44">
                <SafeImage src={r.itemImageUrl} alt={r.itemTitle} className="h-full w-full object-cover" />
              </Link>
              <div className="flex min-w-0 flex-1 flex-col">
                <div className="flex flex-wrap items-start justify-between gap-2">
                  <Link to={`/objets/${r.itemId}`} className="font-semibold text-slate-900 hover:text-coral-600">{r.itemTitle}</Link>
                  <Badge tone={st.tone}>{st.label}</Badge>
                </div>
                <p className="mt-1 text-sm text-slate-500">
                  {mode === 'renter' ? `Propriétaire : ${r.ownerName}` : `Locataire : ${r.renterName}`}
                </p>
                <p className="mt-1 text-sm text-slate-700">Du {formatDate(r.startDate)} au {formatDate(r.endDate)}</p>
                <div className="mt-2 flex flex-wrap gap-x-5 gap-y-1 text-sm text-slate-600">
                  <span>Total : <strong className="text-slate-900">{formatMoney(r.totalPrice)}</strong></span>
                  <span>{DEPOSIT_STATUS[r.depositStatus]} ({formatMoney(r.depositAmount)})</span>
                  {r.latePenalty > 0 && <span className="text-rose-700">Pénalité de retard : {formatMoney(r.latePenalty)}</span>}
                </div>
                {r.actualReturnDate && <p className="mt-1 text-sm text-slate-500">Rendu le {formatDate(r.actualReturnDate)}</p>}
                {r.soapSummary?.lateReturnMessage && <p className="mt-1 text-sm text-slate-500">{r.soapSummary.lateReturnMessage}</p>}

                <div className="mt-4 flex flex-wrap gap-2 sm:mt-auto sm:pt-4">
                  {mode === 'owner' && r.status === 'PENDING' && (
                    <>
                      <Button size="sm" icon={CheckCircle2} loading={busy} onClick={() => act(r, rentalApi.accept, 'Demande acceptée.')}>Accepter</Button>
                      <Button size="sm" variant="danger" icon={XCircle} disabled={busy} onClick={() => act(r, rentalApi.reject, 'Demande refusée.')}>Refuser</Button>
                    </>
                  )}
                  {mode === 'renter' && (r.status === 'PENDING' || r.status === 'ACCEPTED') && (
                    <Button size="sm" variant="danger" icon={XCircle} loading={busy} onClick={() => act(r, rentalApi.cancel, 'Location annulée.')}>Annuler</Button>
                  )}
                  {(r.status === 'ACCEPTED' || r.status === 'ACTIVE') && (
                    <Button size="sm" variant="secondary" icon={RotateCcw} disabled={busy} onClick={() => setReturning(r)}>Enregistrer le retour</Button>
                  )}
                  {mode === 'renter' && r.status === 'COMPLETED' && !r.reviewed && (
                    <Button size="sm" variant="secondary" icon={Star} onClick={() => setReviewing(r)}>Laisser un avis</Button>
                  )}
                  {mode === 'renter' && r.status === 'COMPLETED' && r.reviewed && (
                    <span className="inline-flex items-center gap-1.5 text-sm text-slate-500"><Star className="h-4 w-4 fill-amber-400 text-amber-400" /> Avis envoyé</span>
                  )}
                </div>
              </div>
            </li>
          )
        })}
      </ul>

      <ReturnModal
        rental={returning}
        onClose={() => setReturning(null)}
        onDone={(updated) => {
          setRentals((list) => list?.map((x) => (x.id === updated.id ? updated : x)) ?? null)
          setReturning(null)
          toast.success('Retour enregistré.')
        }}
      />
      <ReviewModal
        rental={reviewing}
        onClose={() => setReviewing(null)}
        onDone={(id) => {
          setRentals((list) => list?.map((x) => (x.id === id ? { ...x, reviewed: true } : x)) ?? null)
          setReviewing(null)
          toast.success('Merci pour votre avis.')
        }}
      />
    </>
  )
}

function ReturnModal({ rental, onClose, onDone }: { rental: Rental | null; onClose: () => void; onDone: (r: Rental) => void }) {
  const toast = useToast()
  const [date, setDate] = useState(todayISO())
  const [loading, setLoading] = useState(false)
  useEffect(() => { if (rental) setDate(todayISO()) }, [rental])

  const submit = async () => {
    if (!rental) return
    setLoading(true)
    try {
      onDone(await rentalApi.complete(rental.id, date))
    } catch (e) {
      toast.error(getErrorMessage(e))
    } finally {
      setLoading(false)
    }
  }

  return (
    <Modal open={!!rental} onClose={onClose} title="Enregistrer le retour">
      {rental && (
        <div className="space-y-4">
          <p className="text-sm text-slate-600">
            {rental.itemTitle} — retour prévu le {formatDate(rental.endDate)}. Un retard entraîne une pénalité et la retenue de la caution.
          </p>
          <Field label="Date de retour effective" htmlFor="return-date">
            <input id="return-date" type="date" value={date} min={rental.startDate} onChange={(e) => setDate(e.target.value)} className={inputClass} />
          </Field>
          <div className="flex justify-end gap-2">
            <Button variant="ghost" onClick={onClose}>Annuler</Button>
            <Button loading={loading} disabled={!date} onClick={submit}>Valider le retour</Button>
          </div>
        </div>
      )}
    </Modal>
  )
}

function ReviewModal({ rental, onClose, onDone }: { rental: Rental | null; onClose: () => void; onDone: (rentalId: number) => void }) {
  const toast = useToast()
  const [rating, setRating] = useState(5)
  const [comment, setComment] = useState('')
  const [loading, setLoading] = useState(false)
  useEffect(() => { if (rental) { setRating(5); setComment('') } }, [rental])

  const submit = async () => {
    if (!rental) return
    setLoading(true)
    try {
      await reviewApi.create(rental.id, rating, comment.trim())
      onDone(rental.id)
    } catch (e) {
      toast.error(getErrorMessage(e))
    } finally {
      setLoading(false)
    }
  }

  return (
    <Modal open={!!rental} onClose={onClose} title="Laisser un avis">
      {rental && (
        <div className="space-y-4">
          <p className="text-sm text-slate-600">Comment s'est passée la location de « {rental.itemTitle} » ?</p>
          <StarInput value={rating} onChange={setRating} />
          <Field label="Commentaire (facultatif)" htmlFor="review-comment">
            <textarea id="review-comment" rows={4} maxLength={1000} value={comment} onChange={(e) => setComment(e.target.value)} className="w-full rounded-xl border-0 p-3.5 text-sm ring-1 ring-slate-300 focus:outline-none focus:ring-2 focus:ring-coral-500" />
          </Field>
          <div className="flex justify-end gap-2">
            <Button variant="ghost" onClick={onClose}>Annuler</Button>
            <Button loading={loading} onClick={submit}>Publier l'avis</Button>
          </div>
        </div>
      )}
    </Modal>
  )
}

function ItemsTab() {
  const toast = useToast()
  const [items, setItems] = useState<Item[] | null>(null)
  const [error, setError] = useState('')
  const [toDelete, setToDelete] = useState<Item | null>(null)
  const [deleting, setDeleting] = useState(false)

  const load = useCallback(() => {
    setError('')
    setItems(null)
    itemApi.mine().then(setItems).catch((e) => setError(getErrorMessage(e)))
  }, [])
  useEffect(() => {
    load()
  }, [load])

  const confirmDelete = async () => {
    if (!toDelete) return
    setDeleting(true)
    try {
      await itemApi.remove(toDelete.id)
      setItems((l) => l?.filter((i) => i.id !== toDelete.id) ?? null)
      toast.success('Objet supprimé.')
      setToDelete(null)
    } catch (e) {
      toast.error(getErrorMessage(e))
    } finally {
      setDeleting(false)
    }
  }

  if (error) return <ErrorState message={error} onRetry={load} />
  if (!items) return <Spinner />
  if (items.length === 0) {
    return <EmptyState icon={Package} title="Vous n'avez rien publié" text="Mettez en location un objet que vous utilisez peu." action={<Link to="/objets/nouveau" className="inline-flex h-10 items-center rounded-xl bg-coral-500 px-4 text-sm font-semibold text-white hover:bg-coral-600">Publier un objet</Link>} />
  }

  return (
    <>
      <ul className="space-y-4">
        {items.map((it) => (
          <li key={it.id} className="flex flex-col gap-4 rounded-2xl bg-white p-4 ring-1 ring-slate-200 sm:flex-row sm:items-center">
            <Link to={`/objets/${it.id}`} className="block h-28 w-full shrink-0 overflow-hidden rounded-xl bg-slate-100 sm:w-40">
              <SafeImage src={it.imageUrl} alt={it.title} className="h-full w-full object-cover" />
            </Link>
            <div className="min-w-0 flex-1">
              <div className="flex flex-wrap items-center gap-2">
                <Link to={`/objets/${it.id}`} className="font-semibold text-slate-900 hover:text-coral-600">{it.title}</Link>
                <Badge tone={ITEM_STATUS[it.status].tone}>{ITEM_STATUS[it.status].label}</Badge>
              </div>
              <p className="mt-1 text-sm text-slate-500">{it.categoryName} · {it.location}</p>
              <p className="mt-1 text-sm text-slate-700">{formatMoney(it.dailyPrice)} / jour · caution {formatMoney(it.depositAmount)}</p>
            </div>
            <div className="flex gap-2">
              <Link to={`/objets/${it.id}/modifier`} className="inline-flex h-8 items-center gap-2 rounded-xl px-3 text-sm font-semibold text-slate-800 ring-1 ring-slate-300 hover:bg-slate-50"><Pencil className="h-4 w-4" /> Modifier</Link>
              <Button size="sm" variant="danger" icon={Trash2} onClick={() => setToDelete(it)}>Supprimer</Button>
            </div>
          </li>
        ))}
      </ul>

      <Modal open={!!toDelete} onClose={() => setToDelete(null)} title="Supprimer cet objet ?">
        <p className="text-sm text-slate-600">« {toDelete?.title} » sera retiré du catalogue. Cette action est définitive.</p>
        <div className="mt-5 flex justify-end gap-2">
          <Button variant="ghost" onClick={() => setToDelete(null)}>Annuler</Button>
          <Button variant="danger" loading={deleting} onClick={confirmDelete}>Supprimer</Button>
        </div>
      </Modal>
    </>
  )
}
