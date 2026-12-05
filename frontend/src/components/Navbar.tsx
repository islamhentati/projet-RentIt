import { useEffect, useRef, useState, type FormEvent } from 'react'
import { Link, NavLink, useNavigate } from 'react-router-dom'
import { CalendarCheck, LayoutDashboard, LogOut, Menu, PlusCircle, Search, UserRound, X } from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import { initials } from '../lib/format'

export function Logo({ className = '' }: { className?: string }) {
  return (
    <Link to="/" className={`flex items-center gap-2 ${className}`} aria-label="RentIt, accueil">
      <span className="flex h-9 w-9 items-center justify-center rounded-xl bg-coral-500 text-lg font-extrabold text-white">R</span>
      <span className="text-xl font-extrabold tracking-tight text-slate-900">Rent<span className="text-coral-500">It</span></span>
    </Link>
  )
}

export default function Navbar() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const [q, setQ] = useState('')
  const [menuOpen, setMenuOpen] = useState(false)
  const [mobileOpen, setMobileOpen] = useState(false)
  const menuRef = useRef<HTMLDivElement>(null)

  useEffect(() => {
    const onClick = (e: MouseEvent) => {
      if (menuRef.current && !menuRef.current.contains(e.target as Node)) setMenuOpen(false)
    }
    document.addEventListener('mousedown', onClick)
    return () => document.removeEventListener('mousedown', onClick)
  }, [])

  const submit = (e: FormEvent) => {
    e.preventDefault()
    setMobileOpen(false)
    navigate(`/catalogue${q.trim() ? `?query=${encodeURIComponent(q.trim())}` : ''}`)
  }

  const doLogout = () => {
    logout()
    setMenuOpen(false)
    setMobileOpen(false)
    navigate('/')
  }

  const linkCls = ({ isActive }: { isActive: boolean }) =>
    `rounded-lg px-3 py-2 text-sm font-medium transition-colors ${isActive ? 'text-coral-600' : 'text-slate-700 hover:bg-slate-100'}`

  return (
    <header className="sticky top-0 z-40 border-b border-slate-200 bg-white/90 backdrop-blur">
      <div className="mx-auto flex h-16 max-w-7xl items-center gap-4 px-4 sm:px-6 lg:px-8">
        <Logo />

        <form onSubmit={submit} className="relative mx-auto hidden max-w-xl flex-1 md:block" role="search">
          <Search className="pointer-events-none absolute left-3.5 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
          <input
            value={q}
            onChange={(e) => setQ(e.target.value)}
            placeholder="Appareil photo, perceuse, tente…"
            aria-label="Rechercher un objet"
            className="h-10 w-full rounded-full border-0 bg-slate-100 pl-10 pr-4 text-sm placeholder:text-slate-500 focus:bg-white focus:outline-none focus:ring-2 focus:ring-coral-500"
          />
        </form>

        <nav className="ml-auto hidden items-center gap-1 md:flex">
          <NavLink to="/catalogue" className={linkCls}>Catalogue</NavLink>
          {user && (
            <NavLink to="/objets/nouveau" className={linkCls}>Publier un objet</NavLink>
          )}
          {user ? (
            <div className="relative ml-2" ref={menuRef}>
              <button
                onClick={() => setMenuOpen((o) => !o)}
                aria-haspopup="menu"
                aria-expanded={menuOpen}
                className="flex items-center gap-2 rounded-full py-1 pl-1 pr-3 ring-1 ring-slate-300 hover:bg-slate-50 focus:outline-none focus-visible:ring-2 focus-visible:ring-coral-500"
              >
                <span className="flex h-8 w-8 items-center justify-center rounded-full bg-coral-500 text-xs font-bold text-white">{initials(user.fullName)}</span>
                <span className="max-w-[110px] truncate text-sm font-medium text-slate-800">{user.fullName.split(' ')[0]}</span>
              </button>
              {menuOpen && (
                <div role="menu" className="absolute right-0 mt-2 w-56 overflow-hidden rounded-xl bg-white py-1 shadow-lg ring-1 ring-slate-200">
                  <div className="border-b border-slate-100 px-4 py-2.5">
                    <p className="truncate text-sm font-semibold text-slate-900">{user.fullName}</p>
                    <p className="truncate text-xs text-slate-500">{user.email}</p>
                  </div>
                  <MenuLink to="/tableau-de-bord" icon={LayoutDashboard} onClick={() => setMenuOpen(false)}>Tableau de bord</MenuLink>
                  <MenuLink to="/tableau-de-bord?onglet=locations" icon={CalendarCheck} onClick={() => setMenuOpen(false)}>Mes locations</MenuLink>
                  <MenuLink to="/profil" icon={UserRound} onClick={() => setMenuOpen(false)}>Mon profil</MenuLink>
                  <button onClick={doLogout} role="menuitem" className="flex w-full items-center gap-2.5 px-4 py-2.5 text-left text-sm text-rose-700 hover:bg-rose-50">
                    <LogOut className="h-4 w-4" /> Se déconnecter
                  </button>
                </div>
              )}
            </div>
          ) : (
            <>
              <Link to="/connexion" className="rounded-lg px-3 py-2 text-sm font-medium text-slate-700 hover:bg-slate-100">Se connecter</Link>
              <Link to="/inscription" className="ml-1 inline-flex h-10 items-center rounded-xl bg-coral-500 px-4 text-sm font-semibold text-white hover:bg-coral-600">Créer un compte</Link>
            </>
          )}
        </nav>

        <button
          className="ml-auto rounded-lg p-2 text-slate-700 hover:bg-slate-100 md:hidden"
          onClick={() => setMobileOpen((o) => !o)}
          aria-label={mobileOpen ? 'Fermer le menu' : 'Ouvrir le menu'}
          aria-expanded={mobileOpen}
        >
          {mobileOpen ? <X className="h-6 w-6" /> : <Menu className="h-6 w-6" />}
        </button>
      </div>

      {mobileOpen && (
        <div className="border-t border-slate-200 bg-white px-4 pb-4 pt-3 md:hidden">
          <form onSubmit={submit} className="relative mb-3" role="search">
            <Search className="pointer-events-none absolute left-3.5 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
            <input value={q} onChange={(e) => setQ(e.target.value)} placeholder="Rechercher un objet" aria-label="Rechercher un objet"
              className="h-11 w-full rounded-full border-0 bg-slate-100 pl-10 pr-4 text-sm focus:bg-white focus:outline-none focus:ring-2 focus:ring-coral-500" />
          </form>
          <div className="flex flex-col">
            <MobileLink to="/catalogue" onClick={() => setMobileOpen(false)}>Catalogue</MobileLink>
            {user ? (
              <>
                <MobileLink to="/objets/nouveau" onClick={() => setMobileOpen(false)}><PlusCircle className="h-4 w-4" /> Publier un objet</MobileLink>
                <MobileLink to="/tableau-de-bord" onClick={() => setMobileOpen(false)}>Tableau de bord</MobileLink>
                <MobileLink to="/profil" onClick={() => setMobileOpen(false)}>Mon profil</MobileLink>
                <button onClick={doLogout} className="mt-1 flex items-center gap-2 rounded-lg px-3 py-3 text-left text-sm font-medium text-rose-700 hover:bg-rose-50">
                  <LogOut className="h-4 w-4" /> Se déconnecter
                </button>
              </>
            ) : (
              <>
                <MobileLink to="/connexion" onClick={() => setMobileOpen(false)}>Se connecter</MobileLink>
                <Link to="/inscription" onClick={() => setMobileOpen(false)} className="mt-2 inline-flex h-11 items-center justify-center rounded-xl bg-coral-500 text-sm font-semibold text-white">Créer un compte</Link>
              </>
            )}
          </div>
        </div>
      )}
    </header>
  )
}

function MenuLink({ to, icon: Icon, onClick, children }: { to: string; icon: typeof LogOut; onClick: () => void; children: string }) {
  return (
    <Link to={to} role="menuitem" onClick={onClick} className="flex items-center gap-2.5 px-4 py-2.5 text-sm text-slate-700 hover:bg-slate-50">
      <Icon className="h-4 w-4 text-slate-400" /> {children}
    </Link>
  )
}

function MobileLink({ to, onClick, children }: { to: string; onClick: () => void; children: React.ReactNode }) {
  return (
    <Link to={to} onClick={onClick} className="flex items-center gap-2 rounded-lg px-3 py-3 text-sm font-medium text-slate-800 hover:bg-slate-50">
      {children}
    </Link>
  )
}
