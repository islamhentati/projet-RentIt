import { useEffect, useState, type FormEvent } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { ArrowRight, CalendarCheck, MapPin, PackageSearch, Search, ShieldCheck, Wallet } from 'lucide-react'
import { categoryApi, itemApi } from '../api/services'
import { getErrorMessage } from '../api/client'
import type { Category, Item } from '../types'
import ItemCard, { ItemCardSkeleton } from '../components/ItemCard'
import { CategoryIcon } from '../lib/categoryIcons'
import { ErrorState } from '../components/ui'

export default function Home() {
  const navigate = useNavigate()
  const [query, setQuery] = useState('')
  const [location, setLocation] = useState('')
  const [categories, setCategories] = useState<Category[]>([])
  const [items, setItems] = useState<Item[] | null>(null)
  const [error, setError] = useState('')

  const load = () => {
    setError('')
    setItems(null)
    Promise.all([categoryApi.list(), itemApi.search({ onlyAvailable: true })])
      .then(([c, i]) => {
        setCategories(c)
        setItems(i)
      })
      .catch((e) => setError(getErrorMessage(e)))
  }
  useEffect(() => {
    load()
  }, [])

  const submit = (e: FormEvent) => {
    e.preventDefault()
    const p = new URLSearchParams()
    if (query.trim()) p.set('query', query.trim())
    if (location.trim()) p.set('location', location.trim())
    navigate(`/catalogue?${p.toString()}`)
  }

  return (
    <>
      <section className="relative overflow-hidden bg-gradient-to-b from-coral-50 to-slate-50">
        <div className="mx-auto max-w-7xl px-4 pb-14 pt-14 sm:px-6 sm:pt-20 lg:px-8">
          <h1 className="max-w-3xl text-4xl font-extrabold leading-[1.1] tracking-tight text-slate-900 sm:text-5xl lg:text-6xl">
            Louez ce dont vous avez besoin, partagez ce que vous possédez.
          </h1>
          <p className="mt-5 max-w-xl text-lg text-slate-600">
            Caméras, vélos, outils, tentes : empruntez à vos voisins pour quelques jours, ou rentabilisez ce qui dort dans votre garage.
          </p>

          <form onSubmit={submit} role="search" className="mt-8 flex max-w-3xl flex-col gap-2 rounded-2xl bg-white p-2 shadow-lg ring-1 ring-slate-200 sm:flex-row sm:items-center">
            <label className="flex flex-1 items-center gap-2.5 px-3">
              <Search className="h-5 w-5 shrink-0 text-slate-400" />
              <input value={query} onChange={(e) => setQuery(e.target.value)} aria-label="Que cherchez-vous ?" placeholder="Que cherchez-vous ?" className="h-12 w-full border-0 bg-transparent text-base placeholder:text-slate-400 focus:outline-none" />
            </label>
            <span className="hidden h-8 w-px bg-slate-200 sm:block" />
            <label className="flex flex-1 items-center gap-2.5 px-3">
              <MapPin className="h-5 w-5 shrink-0 text-slate-400" />
              <input value={location} onChange={(e) => setLocation(e.target.value)} aria-label="Ville" placeholder="Ville" className="h-12 w-full border-0 bg-transparent text-base placeholder:text-slate-400 focus:outline-none" />
            </label>
            <button type="submit" className="h-12 rounded-xl bg-coral-500 px-6 text-base font-semibold text-white hover:bg-coral-600 focus:outline-none focus-visible:ring-2 focus-visible:ring-coral-500 focus-visible:ring-offset-2">
              Rechercher
            </button>
          </form>
        </div>
      </section>

      <section className="mx-auto max-w-7xl px-4 pt-10 sm:px-6 lg:px-8" aria-label="Catégories">
        <div className="flex gap-3 overflow-x-auto pb-2">
          {categories.map((c) => (
            <Link
              key={c.id}
              to={`/catalogue?categoryId=${c.id}`}
              className="flex shrink-0 items-center gap-2.5 rounded-full bg-white px-4 py-2.5 text-sm font-medium text-slate-800 ring-1 ring-slate-200 transition-colors hover:bg-coral-50 hover:text-coral-700 hover:ring-coral-200"
            >
              <CategoryIcon name={c.icon} className="h-4 w-4" /> {c.name}
            </Link>
          ))}
        </div>
      </section>

      <section className="mx-auto max-w-7xl px-4 pt-10 sm:px-6 lg:px-8">
        <div className="mb-6 flex items-end justify-between gap-4">
          <h2 className="text-2xl font-bold tracking-tight text-slate-900">Disponibles en ce moment</h2>
          <Link to="/catalogue" className="inline-flex items-center gap-1 text-sm font-semibold text-coral-600 hover:text-coral-700">
            Tout voir <ArrowRight className="h-4 w-4" />
          </Link>
        </div>
        {error ? (
          <ErrorState message={error} onRetry={load} />
        ) : (
          <div className="grid gap-5 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4">
            {items === null
              ? Array.from({ length: 8 }).map((_, i) => <ItemCardSkeleton key={i} />)
              : items.slice(0, 8).map((it) => <ItemCard key={it.id} item={it} />)}
          </div>
        )}
      </section>

      <section className="mx-auto max-w-7xl px-4 pt-20 sm:px-6 lg:px-8">
        <h2 className="text-2xl font-bold tracking-tight text-slate-900">Comment ça marche</h2>
        <ol className="mt-6 grid gap-5 md:grid-cols-3">
          {[
            { icon: PackageSearch, title: 'Trouvez un objet', text: 'Filtrez par catégorie, ville et prix, puis consultez les avis des précédents locataires.' },
            { icon: CalendarCheck, title: 'Choisissez vos dates', text: 'La disponibilité, le prix et la caution sont calculés avant que vous envoyiez la demande.' },
            { icon: Wallet, title: 'Récupérez, utilisez, rendez', text: 'Le propriétaire valide la demande. La caution vous est restituée au retour dans les délais.' }
          ].map((s, i) => (
            <li key={s.title} className="rounded-2xl bg-white p-6 ring-1 ring-slate-200">
              <div className="flex items-center gap-3">
                <span className="flex h-11 w-11 items-center justify-center rounded-xl bg-coral-50 text-coral-600"><s.icon className="h-5 w-5" /></span>
                <span className="text-sm font-semibold text-slate-400">Étape {i + 1}</span>
              </div>
              <h3 className="mt-4 text-lg font-semibold text-slate-900">{s.title}</h3>
              <p className="mt-1.5 text-sm leading-relaxed text-slate-600">{s.text}</p>
            </li>
          ))}
        </ol>
      </section>

      <section className="mx-auto max-w-7xl px-4 pt-16 sm:px-6 lg:px-8">
        <div className="flex flex-col items-start justify-between gap-6 rounded-3xl bg-slate-900 p-8 sm:p-12 md:flex-row md:items-center">
          <div>
            <h2 className="text-2xl font-bold text-white sm:text-3xl">Un objet que vous utilisez peu ?</h2>
            <p className="mt-2 max-w-lg text-slate-300">Publiez-le en quelques minutes et fixez votre prix par jour et votre caution.</p>
          </div>
          <Link to="/objets/nouveau" className="inline-flex h-12 shrink-0 items-center gap-2 rounded-xl bg-coral-500 px-6 font-semibold text-white hover:bg-coral-400">
            <ShieldCheck className="h-5 w-5" /> Publier un objet
          </Link>
        </div>
      </section>
    </>
  )
}
