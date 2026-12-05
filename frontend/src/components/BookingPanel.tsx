import { useEffect, useState } from 'react'
import { useLocation, useNavigate } from 'react-router-dom'
import { CalendarDays, CircleAlert, CircleCheck, ShieldCheck } from 'lucide-react'
import { rentalApi } from '../api/services'
import { getErrorMessage } from '../api/client'
import { useAuth } from '../context/AuthContext'
import { useToast } from '../context/ToastContext'
import type { Item, RentalPreview } from '../types'
import { formatDate, formatMoney, todayISO } from '../lib/format'
import { Button, Field, inputClass } from './ui'

export default function BookingPanel({ item }: { item: Item }) {
  const { user } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const toast = useToast()

  const today = todayISO()
  const [start, setStart] = useState('')
  const [end, setEnd] = useState('')
  const [booked, setBooked] = useState<[string, string][]>([])
  const [preview, setPreview] = useState<RentalPreview | null>(null)
  const [previewError, setPreviewError] = useState('')
  const [previewLoading, setPreviewLoading] = useState(false)
  const [submitting, setSubmitting] = useState(false)

  useEffect(() => {
    rentalApi.booked(item.id).then(setBooked).catch(() => setBooked([]))
  }, [item.id])

  const datesOk = !!start && !!end && end >= start

  // Prévisualisation (services SOAP : disponibilité, validation, prix, caution).
  useEffect(() => {
    setPreview(null)
    setPreviewError('')
    if (!datesOk) return
    let cancelled = false
    setPreviewLoading(true)
    const t = window.setTimeout(() => {
      rentalApi
        .preview(item.id, start, end)
        .then((p) => !cancelled && setPreview(p))
        .catch((e) => !cancelled && setPreviewError(getErrorMessage(e)))
        .finally(() => !cancelled && setPreviewLoading(false))
    }, 300)
    return () => {
      cancelled = true
      window.clearTimeout(t)
    }
  }, [item.id, start, end, datesOk, user?.id])

  const isOwner = user?.id === item.ownerId
  const itemBookable = item.status === 'AVAILABLE'
  const canSubmit = datesOk && preview?.available && preview.valid && itemBookable

  const submit = async () => {
    if (!user) {
      navigate('/connexion', { state: { from: location.pathname } })
      return
    }
    setSubmitting(true)
    try {
      await rentalApi.create(item.id, start, end)
      toast.success('Demande envoyée. Le propriétaire doit maintenant la valider.')
      navigate('/tableau-de-bord?onglet=locations')
    } catch (e) {
      toast.error(getErrorMessage(e))
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <aside className="rounded-2xl bg-white p-6 shadow-md ring-1 ring-slate-200 lg:sticky lg:top-24">
      <p>
        <span className="text-3xl font-bold text-slate-900">{formatMoney(item.dailyPrice)}</span>
        <span className="text-slate-500"> / jour</span>
      </p>

      {isOwner ? (
        <p className="mt-4 rounded-xl bg-slate-50 p-4 text-sm text-slate-600">Cet objet est à vous. Gérez-le depuis votre tableau de bord.</p>
      ) : !itemBookable ? (
        <p className="mt-4 flex items-start gap-2 rounded-xl bg-amber-50 p-4 text-sm text-amber-800">
          <CircleAlert className="mt-0.5 h-4 w-4 shrink-0" /> Cet objet n'est pas réservable pour le moment.
        </p>
      ) : (
        <>
          <div className="mt-5 grid grid-cols-2 gap-3">
            <Field label="Début" htmlFor="start">
              <input id="start" type="date" min={today} value={start} onChange={(e) => { setStart(e.target.value); if (end && e.target.value > end) setEnd('') }} className={inputClass} />
            </Field>
            <Field label="Fin" htmlFor="end">
              <input id="end" type="date" min={start || today} value={end} onChange={(e) => setEnd(e.target.value)} className={inputClass} />
            </Field>
          </div>

          {booked.length > 0 && (
            <div className="mt-4 rounded-xl bg-slate-50 p-3 text-sm text-slate-600">
              <p className="mb-1.5 flex items-center gap-1.5 font-medium text-slate-700"><CalendarDays className="h-4 w-4" /> Déjà réservé</p>
              <ul className="space-y-0.5">
                {booked.map(([s, e], i) => (
                  <li key={i}>{formatDate(s)} → {formatDate(e)}</li>
                ))}
              </ul>
            </div>
          )}

          <div className="mt-5" aria-live="polite">
            {previewLoading && <p className="text-sm text-slate-500">Calcul du prix et vérification des disponibilités…</p>}
            {previewError && <p className="rounded-xl bg-rose-50 p-3 text-sm text-rose-700">{previewError}</p>}
            {!previewLoading && preview && (
              <div className="space-y-4">
                <div className={`flex items-start gap-2 rounded-xl p-3 text-sm ${preview.available ? 'bg-emerald-50 text-emerald-800' : 'bg-rose-50 text-rose-800'}`}>
                  {preview.available ? <CircleCheck className="mt-0.5 h-4 w-4 shrink-0" /> : <CircleAlert className="mt-0.5 h-4 w-4 shrink-0" />}
                  <span>{preview.availabilityMessage}</span>
                </div>
                {preview.available && !preview.valid && (
                  <div className="flex items-start gap-2 rounded-xl bg-amber-50 p-3 text-sm text-amber-800">
                    <CircleAlert className="mt-0.5 h-4 w-4 shrink-0" /> <span>{preview.validationMessage}</span>
                  </div>
                )}
                {preview.available && (
                  <dl className="space-y-2 text-sm">
                    <Row label={`${formatMoney(preview.dailyPrice)} × ${preview.days} jour${preview.days > 1 ? 's' : ''}`} value={formatMoney(preview.subtotal)} />
                    <Row label="Frais de service" value={formatMoney(preview.serviceFee)} />
                    <div className="border-t border-slate-200 pt-2">
                      <Row label="Total à payer" value={formatMoney(preview.totalPrice)} strong />
                    </div>
                    <div className="flex items-start gap-2 rounded-xl bg-slate-50 p-3 text-slate-600">
                      <ShieldCheck className="mt-0.5 h-4 w-4 shrink-0 text-slate-400" />
                      <span>Caution de {formatMoney(preview.depositAmount)}. {preview.depositRule}</span>
                    </div>
                  </dl>
                )}
              </div>
            )}
          </div>

          <Button onClick={submit} loading={submitting} disabled={!!user && !canSubmit} size="lg" className="mt-5 w-full">
            {user ? 'Envoyer la demande' : 'Se connecter pour réserver'}
          </Button>
          {user && <p className="mt-2 text-center text-xs text-slate-500">Le propriétaire doit accepter votre demande avant la location.</p>}
        </>
      )}
    </aside>
  )
}

function Row({ label, value, strong }: { label: string; value: string; strong?: boolean }) {
  return (
    <div className={`flex items-center justify-between gap-4 ${strong ? 'text-base font-bold text-slate-900' : 'text-slate-600'}`}>
      <dt>{label}</dt>
      <dd>{value}</dd>
    </div>
  )
}

