import { useEffect, useState, type FormEvent } from 'react'
import { useAuth } from '../context/AuthContext'
import { useToast } from '../context/ToastContext'
import { reviewApi, userApi } from '../api/services'
import { getErrorMessage } from '../api/client'
import type { Review } from '../types'
import { initials } from '../lib/format'
import { Button, Field, inputClass } from '../components/ui'
import { StarRating } from '../components/StarRating'
import ReviewList from '../components/ReviewList'

export default function Profile() {
  const { user, setUser } = useAuth()
  const toast = useToast()
  const [fullName, setFullName] = useState(user?.fullName ?? '')
  const [phone, setPhone] = useState(user?.phone ?? '')
  const [address, setAddress] = useState(user?.address ?? '')
  const [saving, setSaving] = useState(false)
  const [reviews, setReviews] = useState<Review[]>([])

  useEffect(() => {
    if (user) reviewApi.byUser(user.id).then(setReviews).catch(() => setReviews([]))
  }, [user?.id])

  if (!user) return null

  const submit = async (e: FormEvent) => {
    e.preventDefault()
    setSaving(true)
    try {
      setUser(await userApi.updateMe({ fullName: fullName.trim(), phone: phone.trim() || undefined, address: address.trim() || undefined }))
      toast.success('Profil mis à jour.')
    } catch (err) {
      toast.error(getErrorMessage(err))
    } finally {
      setSaving(false)
    }
  }

  return (
    <div className="mx-auto max-w-3xl px-4 py-8 sm:px-6">
      <div className="flex items-center gap-4">
        <span className="flex h-16 w-16 items-center justify-center rounded-full bg-coral-500 text-xl font-bold text-white">{initials(user.fullName)}</span>
        <div>
          <h1 className="text-2xl font-bold tracking-tight text-slate-900">{user.fullName}</h1>
          <div className="mt-1 flex items-center gap-2 text-sm text-slate-500">
            <StarRating value={user.averageRating} />
            <span>{reviews.length ? `${reviews.length} avis reçus` : 'Aucun avis reçu'}</span>
          </div>
        </div>
      </div>

      <form onSubmit={submit} className="mt-8 space-y-5 rounded-2xl bg-white p-6 ring-1 ring-slate-200">
        <h2 className="text-lg font-semibold text-slate-900">Mes informations</h2>
        <Field label="Nom complet" htmlFor="p-name"><input id="p-name" required value={fullName} onChange={(e) => setFullName(e.target.value)} className={inputClass} /></Field>
        <Field label="Adresse e-mail" htmlFor="p-email" hint="L'adresse e-mail ne peut pas être modifiée."><input id="p-email" value={user.email} disabled className={inputClass} /></Field>
        <div className="grid gap-5 sm:grid-cols-2">
          <Field label="Téléphone" htmlFor="p-phone"><input id="p-phone" type="tel" value={phone} onChange={(e) => setPhone(e.target.value)} className={inputClass} /></Field>
          <Field label="Adresse" htmlFor="p-address"><input id="p-address" value={address} onChange={(e) => setAddress(e.target.value)} className={inputClass} /></Field>
        </div>
        <div className="flex justify-end"><Button type="submit" loading={saving}>Enregistrer</Button></div>
      </form>

      <section className="mt-8">
        <h2 className="mb-4 text-lg font-semibold text-slate-900">Avis reçus en tant que propriétaire</h2>
        <ReviewList reviews={reviews} />
      </section>
    </div>
  )
}
