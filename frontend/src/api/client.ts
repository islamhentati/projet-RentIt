import axios, { AxiosError } from 'axios'

const TOKEN_KEY = 'rentit.token'
const USER_KEY = 'rentit.user'

export const tokenStore = {
  get: () => localStorage.getItem(TOKEN_KEY),
  set: (t: string) => localStorage.setItem(TOKEN_KEY, t),
  clear: () => {
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(USER_KEY)
  },
  getUser: () => localStorage.getItem(USER_KEY),
  setUser: (u: string) => localStorage.setItem(USER_KEY, u)
}

export const api = axios.create({
  baseURL: '/api',
  headers: { 'Content-Type': 'application/json' }
})

api.interceptors.request.use((config) => {
  const token = tokenStore.get()
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

// Déconnexion automatique si le token est expiré ou invalide.
api.interceptors.response.use(
  (res) => res,
  (error: AxiosError) => {
    const url = error.config?.url ?? ''
    const isAuthCall = url.startsWith('/auth/')
    if (error.response?.status === 401 && !isAuthCall && tokenStore.get()) {
      tokenStore.clear()
      window.dispatchEvent(new Event('rentit:unauthorized'))
    }
    return Promise.reject(error)
  }
)

/** Extrait un message lisible d'une erreur renvoyée par le backend. */
export function getErrorMessage(error: unknown, fallback = 'Une erreur est survenue. Réessayez dans un instant.'): string {
  if (axios.isAxiosError(error)) {
    const data = error.response?.data as { message?: string } | undefined
    if (data?.message) return data.message
    if (!error.response) return 'Impossible de joindre le serveur. Vérifiez que le backend tourne sur le port 8080.'
    if (error.response.status === 401) return 'Identifiants invalides ou session expirée.'
    if (error.response.status === 403) return "Vous n'avez pas le droit d'effectuer cette action."
  }
  return fallback
}
