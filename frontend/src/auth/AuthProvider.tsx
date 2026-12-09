import { createContext, useContext, useEffect, useMemo, useState, type ReactNode } from 'react'
import { TOKEN_KEY, revokeSession } from '../api/client'

type AuthContextValue = { token: string | null; signIn: (token: string) => void; signOut: () => void }
const AuthContext = createContext<AuthContextValue | null>(null)

export function AuthProvider({ children }: { children: ReactNode }) {
  const [token, setToken] = useState(() => sessionStorage.getItem(TOKEN_KEY))
  useEffect(() => {
    const expired = () => setToken(null)
    window.addEventListener('session-expired', expired)
    return () => window.removeEventListener('session-expired', expired)
  }, [])
  const value = useMemo<AuthContextValue>(() => ({
    token,
    signIn: (next) => { sessionStorage.setItem(TOKEN_KEY, next); setToken(next) },
    signOut: () => { revokeSession(); sessionStorage.removeItem(TOKEN_KEY); setToken(null) },
  }), [token])
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const value = useContext(AuthContext)
  if (!value) throw new Error('useAuth must be used within AuthProvider')
  return value
}
