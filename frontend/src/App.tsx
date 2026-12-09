import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { lazy, Suspense } from 'react'
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import { AuthProvider, useAuth } from './auth/AuthProvider'
import { AppShell } from './layouts/AppShell'
import { AuthPage } from './pages/AuthPage'
import { LoadingBlock } from './components/States'

const Dashboard = lazy(() => import('./pages/Dashboard'))
const Expenses = lazy(() => import('./pages/Expenses'))
const Analytics = lazy(() => import('./pages/Analytics'))
const Receipts = lazy(() => import('./pages/Receipts'))
const AiSummary = lazy(() => import('./pages/AiSummary'))
const queryClient = new QueryClient({ defaultOptions: { queries: { staleTime: 30_000, retry: 1, refetchOnWindowFocus: false } } })

function Guard({ children }: { children: React.ReactNode }) {
  const { token } = useAuth()
  return token ? <>{children}</> : <Navigate to="/login" replace />
}

function RouterView() {
  const { token } = useAuth()
  return <Suspense fallback={<LoadingBlock label="Opening your workspace" />}><Routes>
    <Route path="/login" element={token ? <Navigate to="/" replace /> : <AuthPage mode="login" />} />
    <Route path="/register" element={token ? <Navigate to="/" replace /> : <AuthPage mode="register" />} />
    <Route path="/" element={<Guard><AppShell /></Guard>}>
      <Route index element={<Dashboard />} /><Route path="expenses" element={<Expenses />} /><Route path="analytics" element={<Analytics />} /><Route path="receipts" element={<Receipts />} /><Route path="ai-summary" element={<AiSummary />} />
    </Route>
    <Route path="*" element={<Navigate to={token ? '/' : '/login'} replace />} />
  </Routes></Suspense>
}

export default function App() {
  return <QueryClientProvider client={queryClient}><AuthProvider><BrowserRouter><RouterView /></BrowserRouter></AuthProvider></QueryClientProvider>
}
