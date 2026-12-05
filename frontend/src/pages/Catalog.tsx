import { useEffect, useMemo, useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import { SearchX, SlidersHorizontal, X } from 'lucide-react'
import { categoryApi, itemApi } from '../api/services'
import { getErrorMessage } from '../api/client'
import type { Category, Item, ItemFilters } from '../types'
import ItemCard, { ItemCardSkeleton } from '../components/ItemCard'
import { Button, EmptyState, ErrorState, inputClass } from '../components/ui'
import { CategoryIcon } from '../lib/categoryIcons'

type Sort = 'relevance' | 'price-asc' | 'price-desc' | 'rating'

const num = (v: string | null) => (v && !Number.isNaN(Number(v)) ? Number(v) : undefined)

export default function Catalog() {
  const [params, setParams] = useSearchParams()
  const [categories, setCategories] = useState<Category[]>([])
  const [items, setItems] = useState<Item[] | null>(null)
  const [error, setError] = useState('')
  const [sort, setSort] = useState<Sort>('relevance')
  const [filtersOpen, setFiltersOpen] = useState(false)

  const filters: ItemFilters = useMemo(() => ({
    query: params.get('query') ?? '',
    location: params.get('location') ?? '',
    categoryId: num(params.get('categoryId')),
    minPrice: num(params.get('minPrice')),
    maxPrice: num(params.get('maxPrice')),
    onlyAvailable: params.get('onlyAvailable') === 'true'
  }), [params])

  // Champs texte locaux pour ne pas relancer une requête à chaque frappe.
  const [draft, setDraft] = useState({ query: filters.query ?? '', location: filters.location ?? '', minPrice: String(filters.minPrice ?? ''), maxPrice: String(filters.maxPrice ?? '') })
  useEffect(() => {
    setDraft({ query: filters.query ?? '', location: filters.location ?? '', minPrice: String(filters.minPrice ?? ''), maxPrice: String(filters.maxPrice ?? '') })
  }, [filters.query, filters.location, filters.minPrice, filters.maxPrice])

  useEffect(() => { categoryApi.list().then(setCategories).catch(() => undefined) }, [])

  const load = () => {
    setError('')
    setItems(null)
    itemApi.search(filters).then(setItems).catch((e) => setError(getErrorMessage(e)))
  }
  useEffect(() => {
    load()
  }, [filters])

  const update = (patch: Record<string, string | undefined>) => {
    const next = new URLSearchParams(params)
    Object.entries(patch).forEach(([k, v]) => (v ? next.set(k, v) : next.delete(k)))
    setParams(next, { replace: true })
  }

  const applyDraft = () =>
    update({ query: draft.query.trim(), location: draft.location.trim(), minPrice: draft.minPrice, maxPrice: draft.maxPrice })

  const activeCount = [filters.query, filters.location, filters.categoryId, filters.minPrice, filters.maxPrice, filters.onlyAvailable].filter(Boolean).length

  const sorted = useMemo(() => {
    if (!items) return null
    const copy = [...items]
    if (sort === 'price-asc') copy.sort((a, b) => a.dailyPrice - b.dailyPrice)
    if (sort === 'price-desc') copy.sort((a, b) => b.dailyPrice - a.dailyPrice)
    if (sort === 'rating') copy.sort((a, b) => (b.averageRating ?? 0) - (a.averageRating ?? 0))
    return copy
  }, [items, sort])

  const panel = (
    <div className="space-y-6">
      <div>
        <label htmlFor="f-query" className="mb-1.5 block text-sm font-medium text-slate-700">Mot-clé</label>
        <input id="f-query" value={draft.query} onChange={(e) => setDraft({ ...draft, query: e.target.value })} onKeyDown={(e) => e.key === 'Enter' && applyDraft()} placeholder="Drone, perceuse…" className={inputClass} />
      </div>
      <div>
        <label htmlFor="f-loc" className="mb-1.5 block text-sm font-medium text-slate-700">Ville</label>
        <input id="f-loc" value={draft.location} onChange={(e) => setDraft({ ...draft, location: e.target.value })} onKeyDown={(e) => e.key === 'Enter' && applyDraft()} placeholder="Lyon, Paris…" className={inputClass} />
      </div>
      <fieldset>
        <legend className="mb-2 text-sm font-medium text-slate-700">Catégorie</legend>
        <div className="flex flex-col gap-1">
          <CatOption active={!filters.categoryId} onClick={() => update({ categoryId: undefined })}>Toutes</CatOption>
          {categories.map((c) => (
            <CatOption key={c.id} active={filters.categoryId === c.id} onClick={() => update({ categoryId: String(c.id) })}>
              <CategoryIcon name={c.icon} className="h-4 w-4" /> {c.name}
            </CatOption>
          ))}
        </div>
      </fieldset>
      <fieldset>
        <legend className="mb-2 text-sm font-medium text-slate-700">Prix par jour (€)</legend>
        <div className="flex items-center gap-2">
          <input type="number" min={0} inputMode="decimal" aria-label="Prix minimum" placeholder="Min" value={draft.minPrice} onChange={(e) => setDraft({ ...draft, minPrice: e.target.value })} onKeyDown={(e) => e.key === 'Enter' && applyDraft()} className={inputClass} />
          <span className="text-slate-400">–</span>
          <input type="number" min={0} inputMode="decimal" aria-label="Prix maximum" placeholder="Max" value={draft.maxPrice} onChange={(e) => setDraft({ ...draft, maxPrice: e.target.value })} onKeyDown={(e) => e.key === 'Enter' && applyDraft()} className={inputClass} />
        </div>
      </fieldset>
      <label className="flex cursor-pointer items-center gap-3 text-sm text-slate-700">
        <input type="checkbox" checked={filters.onlyAvailable} onChange={(e) => update({ onlyAvailable: e.target.checked ? 'true' : undefined })} className="h-4 w-4 rounded border-slate-300 text-coral-500 focus:ring-coral-500" />
        Uniquement les objets disponibles
      </label>
      <div className="flex gap-2">
        <Button onClick={() => { applyDraft(); setFiltersOpen(false) }} className="flex-1">Appliquer</Button>
        {activeCount > 0 && <Button variant="secondary" onClick={() => { setParams({}, { replace: true }); setFiltersOpen(false) }}>Réinitialiser</Button>}
      </div>
    </div>
  )

  return (
    <div className="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8">
      <div className="mb-6 flex flex-wrap items-end justify-between gap-3">
        <div>
          <h1 className="text-3xl font-bold tracking-tight text-slate-900">Catalogue</h1>
          <p className="mt-1 text-sm text-slate-500" aria-live="polite">
            {sorted ? `${sorted.length} objet${sorted.length > 1 ? 's' : ''}` : 'Recherche en cours…'}
          </p>
        </div>
        <div className="flex items-center gap-2">
          <Button variant="secondary" icon={SlidersHorizontal} className="lg:hidden" onClick={() => setFiltersOpen(true)}>
            Filtres{activeCount > 0 ? ` (${activeCount})` : ''}
          </Button>
          <label className="flex items-center gap-2 text-sm text-slate-600">
            <span className="hidden sm:inline">Trier par</span>
            <select value={sort} onChange={(e) => setSort(e.target.value as Sort)} className="h-10 rounded-xl border-0 bg-white pl-3 pr-8 text-sm ring-1 ring-slate-300 focus:outline-none focus:ring-2 focus:ring-coral-500">
              <option value="relevance">Pertinence</option>
              <option value="price-asc">Prix croissant</option>
              <option value="price-desc">Prix décroissant</option>
              <option value="rating">Mieux notés</option>
            </select>
          </label>
        </div>
      </div>

      <div className="grid gap-8 lg:grid-cols-[280px_1fr]">
        <aside className="hidden self-start rounded-2xl bg-white p-5 ring-1 ring-slate-200 lg:sticky lg:top-24 lg:block">{panel}</aside>

        <section>
          {error ? (
            <ErrorState message={error} onRetry={load} />
          ) : sorted && sorted.length === 0 ? (
            <EmptyState icon={SearchX} title="Aucun objet ne correspond" text="Essayez d'élargir votre recherche ou de retirer un filtre." action={<Button variant="secondary" onClick={() => setParams({}, { replace: true })}>Réinitialiser les filtres</Button>} />
          ) : (
            <div className="grid gap-5 sm:grid-cols-2 xl:grid-cols-3">
              {sorted === null ? Array.from({ length: 6 }).map((_, i) => <ItemCardSkeleton key={i} />) : sorted.map((it) => <ItemCard key={it.id} item={it} />)}
            </div>
          )}
        </section>
      </div>

      {filtersOpen && (
        <div className="fixed inset-0 z-50 lg:hidden" role="dialog" aria-modal="true" aria-label="Filtres">
          <div className="absolute inset-0 bg-slate-900/50" onClick={() => setFiltersOpen(false)} />
          <div className="absolute inset-x-0 bottom-0 max-h-[88vh] overflow-y-auto rounded-t-2xl bg-white p-5 shadow-xl">
            <div className="mb-4 flex items-center justify-between">
              <h2 className="text-lg font-semibold">Filtres</h2>
              <button onClick={() => setFiltersOpen(false)} aria-label="Fermer" className="rounded-lg p-1 text-slate-500 hover:bg-slate-100"><X className="h-5 w-5" /></button>
            </div>
            {panel}
          </div>
        </div>
      )}
    </div>
  )
}

function CatOption({ active, onClick, children }: { active: boolean; onClick: () => void; children: React.ReactNode }) {
  return (
    <button type="button" onClick={onClick} aria-pressed={active} className={`flex items-center gap-2.5 rounded-lg px-3 py-2 text-left text-sm transition-colors ${active ? 'bg-coral-50 font-semibold text-coral-700' : 'text-slate-700 hover:bg-slate-50'}`}>
      {children}
    </button>
  )
}
