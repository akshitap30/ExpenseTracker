import { AlertCircle, LoaderCircle, Sparkles } from 'lucide-react'

export function PageError({ message, retry }: { message: string; retry?: () => void }) {
  return <div className="state-card state-error" role="alert"><AlertCircle size={20} /><div><strong>We hit a snag</strong><p>{message}</p>{retry && <button className="text-button" onClick={retry}>Try again</button>}</div></div>
}

export function LoadingBlock({ label = 'Gathering your numbers' }: { label?: string }) {
  return <div className="loading-block" role="status"><LoaderCircle className="spin" size={20} /><span>{label}…</span></div>
}

export function EmptyState({ title, detail, action }: { title: string; detail: string; action?: React.ReactNode }) {
  return <div className="empty-state"><div className="empty-orbit"><Sparkles size={22} /></div><h3>{title}</h3><p>{detail}</p>{action}</div>
}
