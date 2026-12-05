import { Link } from 'react-router-dom'
import { Compass } from 'lucide-react'
import { EmptyState } from '../components/ui'

export default function NotFound() {
  return (
    <div className="mx-auto max-w-xl px-4 py-20">
      <EmptyState icon={Compass} title="Page introuvable" text="Le lien est peut-être erroné, ou la page a été déplacée." action={<Link to="/" className="inline-flex h-10 items-center rounded-xl bg-coral-500 px-4 text-sm font-semibold text-white hover:bg-coral-600">Retour à l'accueil</Link>} />
    </div>
  )
}
