import { Star } from 'lucide-react'

export function StarRating({ value, size = 'sm' }: { value?: number | null; size?: 'sm' | 'md' }) {
  const v = value ?? 0
  const cls = size === 'md' ? 'h-5 w-5' : 'h-4 w-4'
  return (
    <span className="inline-flex items-center gap-0.5" role="img" aria-label={`Note ${v.toFixed(1)} sur 5`}>
      {[1, 2, 3, 4, 5].map((i) => (
        <Star key={i} className={`${cls} ${v >= i - 0.25 ? 'fill-amber-400 text-amber-400' : v >= i - 0.75 ? 'fill-amber-200 text-amber-400' : 'text-slate-300'}`} />
      ))}
    </span>
  )
}

export function StarInput({ value, onChange }: { value: number; onChange: (v: number) => void }) {
  return (
    <div className="inline-flex items-center gap-1" role="radiogroup" aria-label="Note">
      {[1, 2, 3, 4, 5].map((i) => (
        <button
          key={i}
          type="button"
          role="radio"
          aria-checked={value === i}
          aria-label={`${i} étoile${i > 1 ? 's' : ''}`}
          onClick={() => onChange(i)}
          className="rounded p-0.5 focus:outline-none focus-visible:ring-2 focus-visible:ring-coral-500"
        >
          <Star className={`h-7 w-7 transition-colors ${value >= i ? 'fill-amber-400 text-amber-400' : 'text-slate-300 hover:text-amber-300'}`} />
        </button>
      ))}
    </div>
  )
}
