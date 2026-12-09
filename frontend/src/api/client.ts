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

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401 && sessionStorage.getItem(TOKEN_KEY)) {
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
