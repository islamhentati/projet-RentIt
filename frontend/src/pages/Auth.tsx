import { useState, type FormEvent } from 'react'
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { getErrorMessage } from '../api/client'
import { Button, Field, inputClass } from '../components/ui'
import { Logo } from '../components/Navbar'

function Shell({ title, subtitle, children, footer }: { title: string; subtitle: string; children: React.ReactNode; footer: React.ReactNode }) {
  return (
    <div className="mx-auto flex min-h-[calc(100vh-4rem)] max-w-md flex-col justify-center px-4 py-12">
      <Logo className="mb-8 justify-center" />
      <div className="rounded-2xl bg-white p-7 shadow-sm ring-1 ring-slate-200">
        <h1 className="text-2xl font-bold tracking-tight text-slate-900">{title}</h1>
        <p className="mt-1 text-sm text-slate-500">{subtitle}</p>
        <div className="mt-6">{children}</div>
      </div>
      <p className="mt-6 text-center text-sm text-slate-600">{footer}</p>
    </div>
  )
}

export function Login() {
  const { user, login } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const from = (location.state as { from?: string } | null)?.from ?? '/'
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  if (user) return <Navigate to={from} replace />

  const submit = async (e: FormEvent) => {
    e.preventDefault()
    setError('')
    setLoading(true)
    try {
      await login(email.trim(), password)
      navigate(from, { replace: true })
    } catch (err) {
      setError(getErrorMessage(err, 'Connexion impossible. Vérifiez votre e-mail et votre mot de passe.'))
    } finally {
      setLoading(false)
    }
  }

  return (
    <Shell title="Bon retour" subtitle="Connectez-vous pour louer ou publier des objets." footer={<>Pas encore de compte ? <Link to="/inscription" className="font-semibold text-coral-600 hover:text-coral-700">Créer un compte</Link></>}>
      <form onSubmit={submit} className="space-y-4">
        {error && <div role="alert" className="rounded-xl bg-rose-50 p-3 text-sm text-rose-700">{error}</div>}
        <Field label="Adresse e-mail" htmlFor="email">
          <input id="email" type="email" required autoComplete="email" value={email} onChange={(e) => setEmail(e.target.value)} className={inputClass} placeholder="vous@exemple.fr" />
        </Field>
        <Field label="Mot de passe" htmlFor="password">
          <input id="password" type="password" required autoComplete="current-password" value={password} onChange={(e) => setPassword(e.target.value)} className={inputClass} />
        </Field>
        <Button type="submit" loading={loading} className="w-full" size="lg">Se connecter</Button>
      </form>
    </Shell>
  )
}

export function Register() {
  const { user, register } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({ fullName: '', email: '', password: '', phone: '', address: '' })
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  if (user) return <Navigate to="/" replace />

  const set = (k: keyof typeof form) => (e: React.ChangeEvent<HTMLInputElement>) => setForm({ ...form, [k]: e.target.value })

  const submit = async (e: FormEvent) => {
    e.preventDefault()
    setError('')
    setLoading(true)
    try {
      await register({
        fullName: form.fullName.trim(),
        email: form.email.trim(),
        password: form.password,
        phone: form.phone.trim() || undefined,
        address: form.address.trim() || undefined
      })
      navigate('/', { replace: true })
    } catch (err) {
      setError(getErrorMessage(err))
    } finally {
      setLoading(false)
    }
  }

  return (
    <Shell title="Créer votre compte" subtitle="Quelques secondes pour rejoindre RentIt." footer={<>Déjà inscrit ? <Link to="/connexion" className="font-semibold text-coral-600 hover:text-coral-700">Se connecter</Link></>}>
      <form onSubmit={submit} className="space-y-4">
        {error && <div role="alert" className="rounded-xl bg-rose-50 p-3 text-sm text-rose-700">{error}</div>}
        <Field label="Nom complet" htmlFor="fullName"><input id="fullName" required autoComplete="name" value={form.fullName} onChange={set('fullName')} className={inputClass} /></Field>
        <Field label="Adresse e-mail" htmlFor="r-email"><input id="r-email" type="email" required autoComplete="email" value={form.email} onChange={set('email')} className={inputClass} /></Field>
        <Field label="Mot de passe" htmlFor="r-password" hint="8 caractères minimum."><input id="r-password" type="password" required minLength={8} autoComplete="new-password" value={form.password} onChange={set('password')} className={inputClass} /></Field>
        <div className="grid gap-4 sm:grid-cols-2">
          <Field label="Téléphone (facultatif)" htmlFor="phone"><input id="phone" type="tel" autoComplete="tel" value={form.phone} onChange={set('phone')} className={inputClass} /></Field>
          <Field label="Ville ou adresse (facultatif)" htmlFor="address"><input id="address" autoComplete="street-address" value={form.address} onChange={set('address')} className={inputClass} /></Field>
        </div>
        <Button type="submit" loading={loading} className="w-full" size="lg">Créer mon compte</Button>
      </form>
    </Shell>
  )
}
