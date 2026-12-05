import type { DepositStatus, ItemStatus, RentalStatus } from '../types'

const eur = new Intl.NumberFormat('fr-FR', { style: 'currency', currency: 'EUR', maximumFractionDigits: 2 })
export const formatMoney = (v?: number | null) => eur.format(v ?? 0)

const dateFmt = new Intl.DateTimeFormat('fr-FR', { day: 'numeric', month: 'short', year: 'numeric' })
export const formatDate = (iso?: string | null) =>
  iso ? dateFmt.format(new Date(iso.length === 10 ? iso + 'T00:00:00' : iso)) : '—'

export const toISODate = (d: Date) => {
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${d.getFullYear()}-${m}-${day}`
}
export const todayISO = () => toISODate(new Date())
export const addDaysISO = (iso: string, n: number) => {
  const d = new Date(iso + 'T00:00:00')
  d.setDate(d.getDate() + n)
  return toISODate(d)
}

export const RENTAL_STATUS: Record<RentalStatus, { label: string; tone: string }> = {
  PENDING: { label: 'En attente', tone: 'bg-amber-50 text-amber-700 ring-amber-200' },
  ACCEPTED: { label: 'Acceptée', tone: 'bg-sky-50 text-sky-700 ring-sky-200' },
  ACTIVE: { label: 'En cours', tone: 'bg-indigo-50 text-indigo-700 ring-indigo-200' },
  COMPLETED: { label: 'Terminée', tone: 'bg-emerald-50 text-emerald-700 ring-emerald-200' },
  REJECTED: { label: 'Refusée', tone: 'bg-rose-50 text-rose-700 ring-rose-200' },
  CANCELLED: { label: 'Annulée', tone: 'bg-slate-100 text-slate-600 ring-slate-200' }
}

export const DEPOSIT_STATUS: Record<DepositStatus, string> = {
  PENDING: 'Caution en attente',
  HELD: 'Caution bloquée',
  RELEASED: 'Caution restituée',
  RETAINED: 'Caution retenue'
}

export const ITEM_STATUS: Record<ItemStatus, { label: string; tone: string }> = {
  AVAILABLE: { label: 'Disponible', tone: 'bg-emerald-50 text-emerald-700 ring-emerald-200' },
  UNAVAILABLE: { label: 'Indisponible', tone: 'bg-slate-100 text-slate-600 ring-slate-200' },
  MAINTENANCE: { label: 'En maintenance', tone: 'bg-amber-50 text-amber-700 ring-amber-200' }
}

export const FALLBACK_IMAGE =
  'data:image/svg+xml;utf8,' +
  encodeURIComponent(
    `<svg xmlns="http://www.w3.org/2000/svg" width="800" height="600"><rect width="100%" height="100%" fill="#f1f5f9"/><g fill="none" stroke="#cbd5e1" stroke-width="6" stroke-linecap="round" stroke-linejoin="round" transform="translate(340 240)"><rect x="0" y="0" width="120" height="100" rx="12"/><circle cx="35" cy="35" r="10"/><path d="M0 85l35-30 30 25 25-18 30 28"/></g></svg>`
  )

export const initials = (name: string) =>
  name.split(' ').filter(Boolean).slice(0, 2).map((p) => p[0]?.toUpperCase()).join('')
