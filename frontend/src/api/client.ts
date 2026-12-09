import axios from 'axios'

export const TOKEN_KEY = 'expense-tracker.jwt'

export const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '',
  headers: { Accept: 'application/json' },
  timeout: 20_000,
})

api.interceptors.request.use((config) => {
  const token = sessionStorage.getItem(TOKEN_KEY)
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

export const REFRESH_KEY = 'expense-tracker.refresh'
const sessions = axios.create({ baseURL: api.defaults.baseURL, timeout: 20000 })
let refreshing: Promise<void> | undefined
export function revokeSession() {
  const raw = sessionStorage.getItem(REFRESH_KEY)
  sessionStorage.removeItem(REFRESH_KEY)
  if (raw) void sessions.post('/auth/logout', { refreshToken: raw }).catch(() => {})
}
async function rotate(raw: string) {
  const { data } = await sessions.post('/auth/refresh', { refreshToken: raw })
  if (sessionStorage.getItem(REFRESH_KEY) !== raw) throw new Error('Session changed')
  sessionStorage.setItem(TOKEN_KEY, data.token)
  sessionStorage.setItem(REFRESH_KEY, data.refreshToken)
}
api.interceptors.response.use(
  (response) => response,
  async (error) => {
    if (error.response?.status === 401 && !error.config?.url?.startsWith('/auth/') && sessionStorage.getItem(TOKEN_KEY)) {
      const raw = sessionStorage.getItem(REFRESH_KEY)
      if (raw && !error.config.retried) {
        error.config.retried = true
        try {
          refreshing ??= rotate(raw).finally(() => { refreshing = undefined })
          await refreshing
          return api.request(error.config)
        } catch {
          if (sessionStorage.getItem(REFRESH_KEY) !== raw) return Promise.reject(error)
        }
      }
      sessionStorage.removeItem(REFRESH_KEY)
      sessionStorage.removeItem(TOKEN_KEY)
      window.dispatchEvent(new Event('session-expired'))
    }
    return Promise.reject(error)
  },
)

export function errorMessage(error: unknown, fallback: string) {
  if (axios.isAxiosError(error)) {
    const message = (error.response?.data as { message?: string } | undefined)?.message
    if (message && error.response?.status && error.response.status < 500) return message
    if (!error.response) return 'Cannot reach the ExpenseTracker API. Check that the backend is running.'
  }
  return fallback
}
