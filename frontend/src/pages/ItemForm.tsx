import { useEffect, useState, type FormEvent } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { ArrowLeft } from 'lucide-react'
import { categoryApi, itemApi } from '../api/services'
import { getErrorMessage } from '../api/client'
import { useAuth } from '../context/AuthContext'
import { useToast } from '../context/ToastContext'
import type { Category, ItemStatus } from '../types'
import { Button, ErrorState, Field, inputClass, SafeImage, Spinner } from '../components/ui'

interface FormState {
  title: string
  description: string
  dailyPrice: string
  depositAmount: string
  location: string
  imageUrl: string
  categoryId: string
  status: ItemStatus
}

const EMPTY: FormState = { title: '', description: '', dailyPrice: '', depositAmount: '', location: '', imageUrl: '', categoryId: '', status: 'AVAILABLE' }

export default function ItemForm() {
  const { id } = useParams()
  const editing = !!id
  const { user } = useAuth()
  const navigate = useNavigate()
  const toast = useToast()
  const [form, setForm] = useState<FormState>(EMPTY)
  const [categories, setCategories] = useState<Category[]>([])
  const [loading, setLoading] = useState(true)
  const [loadError, setLoadError] = useState('')
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    let cancelled = false
    setLoading(true)
    Promise.all([categoryApi.list(), editing ? itemApi.get(Number(id)) : Promise.resolve(null)])
      .then(([cats, item]) => {
        if (cancelled) return
        setCategories(cats)
        if (item) {
          if (user && item.ownerId !== user.id && user.role !== 'ADMIN') {
            setLoadError("Vous ne pouvez modifier que vos propres objets.")
            return
          }
          setForm({
            title: item.title,
            description: item.description,
            dailyPrice: String(item.dailyPrice),
            depositAmount: String(item.depositAmount),
            location: item.location,
            imageUrl: item.imageUrl,
            categoryId: String(item.categoryId),
            status: item.status
          })
        } else if (cats.length > 0) {
          setForm((f) => ({ ...f, categoryId: String(cats[0].id) }))
        }
      })
      .catch((e) => !cancelled && setLoadError(getErrorMessage(e)))
      .finally(() => !cancelled && setLoading(false))
    return () => { cancelled = true }
  }, [id, editing, user])

  const set = (k: keyof FormState) => (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>) =>
    setForm({ ...form, [k]: e.target.value })

  const submit = async (e: FormEvent) => {
    e.preventDefault()
    setError('')
    setSaving(true)
    const payload = {
      title: form.title.trim(),
      description: form.description.trim(),
      dailyPrice: Number(form.dailyPrice),
      depositAmount: Number(form.depositAmount),
      location: form.location.trim(),
      imageUrl: form.imageUrl.trim(),
      categoryId: Number(form.categoryId),
      status: form.status
    }
    try {
      const saved = editing ? await itemApi.update(Number(id), payload) : await itemApi.create(payload)
      toast.success(editing ? 'Objet mis à jour.' : 'Objet publié.')
      navigate(`/objets/${saved.id}`)
    } catch (err) {
      setError(getErrorMessage(err))
    } finally {
      setSaving(false)
    }
  }

  if (loading) return <Spinner />
  if (loadError) return <div className="mx-auto max-w-3xl px-4 py-16"><ErrorState message={loadError} /></div>

  return (
    <div className="mx-auto max-w-3xl px-4 py-8 sm:px-6">
      <Link to="/tableau-de-bord?onglet=objets" className="mb-5 inline-flex items-center gap-1.5 text-sm font-medium text-slate-600 hover:text-coral-600">
        <ArrowLeft className="h-4 w-4" /> Mes objets
      </Link>
      <h1 className="text-3xl font-bold tracking-tight text-slate-900">{editing ? "Modifier l'objet" : 'Publier un objet'}</h1>

      <form onSubmit={submit} className="mt-6 space-y-5 rounded-2xl bg-white p-6 ring-1 ring-slate-200">
        {error && <div role="alert" className="rounded-xl bg-rose-50 p-3 text-sm text-rose-700">{error}</div>}

        <Field label="Titre" htmlFor="title"><input id="title" required maxLength={150} value={form.title} onChange={set('title')} className={inputClass} placeholder="Perceuse-visseuse Bosch 18V" /></Field>
        <Field label="Description" htmlFor="description" hint="Ce qui est fourni, l'état, les conditions d'utilisation.">
          <textarea id="description" required rows={5} value={form.description} onChange={set('description')} className="w-full rounded-xl border-0 p-3.5 text-sm ring-1 ring-slate-300 focus:outline-none focus:ring-2 focus:ring-coral-500" />
        </Field>

        <div className="grid gap-5 sm:grid-cols-2">
          <Field label="Catégorie" htmlFor="category">
            <select id="category" required value={form.categoryId} onChange={set('categoryId')} className={inputClass}>
              {categories.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
            </select>
          </Field>
          <Field label="Ville" htmlFor="location"><input id="location" required maxLength={120} value={form.location} onChange={set('location')} className={inputClass} placeholder="Lyon" /></Field>
          <Field label="Prix par jour (€)" htmlFor="dailyPrice"><input id="dailyPrice" type="number" required min={0.01} step="0.01" value={form.dailyPrice} onChange={set('dailyPrice')} className={inputClass} /></Field>
          <Field label="Caution (€)" htmlFor="deposit"><input id="deposit" type="number" required min={0.01} step="0.01" value={form.depositAmount} onChange={set('depositAmount')} className={inputClass} /></Field>
        </div>

        <Field label="Adresse de la photo" htmlFor="imageUrl" hint="Lien direct vers une image (https://…).">
          <input id="imageUrl" type="url" required value={form.imageUrl} onChange={set('imageUrl')} className={inputClass} placeholder="https://" />
        </Field>
        {form.imageUrl && (
          <div className="overflow-hidden rounded-xl bg-slate-100 ring-1 ring-slate-200 sm:w-72">
            <SafeImage src={form.imageUrl} alt="Aperçu de la photo" className="aspect-[4/3] w-full object-cover" />
          </div>
        )}

        {editing && (
          <Field label="Statut" htmlFor="status">
            <select id="status" value={form.status} onChange={set('status')} className={inputClass}>
              <option value="AVAILABLE">Disponible</option>
              <option value="UNAVAILABLE">Indisponible</option>
              <option value="MAINTENANCE">En maintenance</option>
            </select>
          </Field>
        )}

        <div className="flex justify-end gap-2 border-t border-slate-100 pt-5">
          <Button type="button" variant="ghost" onClick={() => navigate(-1)}>Annuler</Button>
          <Button type="submit" loading={saving}>{editing ? 'Enregistrer' : 'Publier'}</Button>
        </div>
      </form>
    </div>
  )
}
