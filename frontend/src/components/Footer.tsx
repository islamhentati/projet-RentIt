import { Link } from 'react-router-dom'
import { Logo } from './Navbar'

export default function Footer() {
  return (
    <footer className="mt-20 border-t border-slate-200 bg-white">
      <div className="mx-auto grid max-w-7xl gap-8 px-4 py-10 sm:px-6 md:grid-cols-3 lg:px-8">
        <div>
          <Logo />
          <p className="mt-3 max-w-xs text-sm text-slate-500">Louez ce dont vous avez besoin, partagez ce que vous possédez.</p>
        </div>
        <div>
          <h3 className="text-sm font-semibold text-slate-900">Explorer</h3>
          <ul className="mt-3 space-y-2 text-sm text-slate-600">
            <li><Link className="hover:text-coral-600" to="/catalogue">Tout le catalogue</Link></li>
            <li><Link className="hover:text-coral-600" to="/catalogue?onlyAvailable=true">Disponibles maintenant</Link></li>
            <li><Link className="hover:text-coral-600" to="/objets/nouveau">Publier un objet</Link></li>
          </ul>
        </div>
        <div>
          <h3 className="text-sm font-semibold text-slate-900">Mon compte</h3>
          <ul className="mt-3 space-y-2 text-sm text-slate-600">
            <li><Link className="hover:text-coral-600" to="/tableau-de-bord">Tableau de bord</Link></li>
            <li><Link className="hover:text-coral-600" to="/profil">Mon profil</Link></li>
          </ul>
        </div>
      </div>
      <div className="border-t border-slate-100 py-4 text-center text-xs text-slate-400">© 2026 RentIt</div>
    </footer>
  )
}
