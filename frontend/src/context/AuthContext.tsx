import { createContext, useCallback, useContext, useEffect, useMemo, useState, type ReactNode } from 'react'
import { authApi, userApi } from '../api/services'
import { tokenStore } from '../api/client'
import type { RegisterPayload, User } from '../types'

interface AuthState {
  user: User | null
  loading: boolean
  login: (email: string, password: string) => Promise<void>
  register: (payload: RegisterPayload) => Promise<void>
  logout: () => void
  setUser: (u: User) => void
}

const AuthContext = createContext<AuthState | null>(null)

function readStoredUser(): User | null {
  try {
    const raw = tokenStore.getUser()
    return raw ? (JSON.parse(raw) as User) : null
  } catch {
    return null
  }
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUserState] = useState<User | null>(() => (tokenStore.get() ? readStoredUser() : null))
  const [loading, setLoading] = useState<boolean>(() => !!tokenStore.get())

  const persist = useCallback((u: User) => {
    tokenStore.setUser(JSON.stringify(u))
    setUserState(u)
  }, [])

  const logout = useCallback(() => {
    tokenStore.clear()
    setUserState(null)
  }, [])

  // Rafraîchit le profil au chargement si un token existe.
  useEffect(() => {
    if (!tokenStore.get()) return
    userApi
      .me()
      .then(persist)
      .catch(() => undefined)
      .finally(() => setLoading(false))
  }, [persist])

  useEffect(() => {
    const onUnauthorized = () => setUserState(null)
    window.addEventListener('rentit:unauthorized', onUnauthorized)
    return () => window.removeEventListener('rentit:unauthorized', onUnauthorized)
  }, [])

  const login = useCallback(async (email: string, password: string) => {
    const res = await authApi.login(email, password)
    tokenStore.set(res.token)
    persist(res.user)
  }, [persist])

  const register = useCallback(async (payload: RegisterPayload) => {
    const res = await authApi.register(payload)
    tokenStore.set(res.token)
    persist(res.user)
  }, [persist])

  const value = useMemo(
    () => ({ user, loading, login, register, logout, setUser: persist }),
    [user, loading, login, register, logout, persist]
  )
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth doit être utilisé dans <AuthProvider>')
  return ctx
}
