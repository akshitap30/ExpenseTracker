import { motion } from 'framer-motion'
import { Activity, ArrowUpRight, BrainCircuit, ChevronDown, LayoutDashboard, Leaf, LogOut, Menu, ReceiptText, X } from 'lucide-react'
import { useState } from 'react'
import { NavLink, Outlet, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/AuthProvider'

const links = [
  { to: '/', label: 'Overview', icon: LayoutDashboard, end: true },
  { to: '/expenses', label: 'Transactions', icon: ReceiptText },
  { to: '/analytics', label: 'Analytics', icon: Activity },
  { to: '/receipts', label: 'Receipts', icon: ArrowUpRight },
  { to: '/ai-summary', label: 'AI review', icon: BrainCircuit, accent: true },
]
const titles: Record<string, [string, string]> = {
  '/': ['Your overview', 'A little clarity goes a long way.'],
  '/expenses': ['Transactions', 'Every small decision, in one place.'],
  '/analytics': ['Your analytics', 'Patterns worth paying attention to.'],
  '/receipts': ['Receipts', 'Keep the details close to the spend.'],
  '/ai-summary': ['Monthly review', 'A thoughtful look at where it went.'],
}

export function AppShell() {
  const [open, setOpen] = useState(false)
  const { signOut } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const [title, subtitle] = titles[location.pathname] ?? titles['/']
  const logout = () => { signOut(); navigate('/login', { replace: true }) }
  return <div className="app-frame">
    {open && <button className="mobile-scrim" aria-label="Close navigation" onClick={() => setOpen(false)} />}
    <aside className={`sidebar ${open ? 'sidebar-open' : ''}`}>
      <div className="sidebar-brand"><NavLink to="/" className="brand"><span className="brand-mark"><Leaf size={17} /></span><span>expense<span className="brand-light">tracker</span></span></NavLink><button className="icon-button sidebar-close" aria-label="Close navigation" onClick={() => setOpen(false)}><X size={18} /></button></div>
      <div className="workspace-switch"><div className="workspace-avatar">M</div><div><strong>My workspace</strong><span>Personal account</span></div><ChevronDown size={14} /></div>
      <div className="nav-caption">YOUR MONEY</div>
      <nav className="side-nav" aria-label="Main navigation">{links.map(({ to, label, icon: Icon, end, accent }) => <NavLink key={to} to={to} end={end} onClick={() => setOpen(false)} className={({ isActive }) => `nav-link ${isActive ? 'active' : ''} ${accent ? 'nav-ai' : ''}`}><Icon size={17} strokeWidth={1.8} /><span>{label}</span>{accent && <span className="nav-new">AI</span>}</NavLink>)}</nav>
      <div className="sidebar-lower"><div className="tiny-insight"><span className="insight-icon"><BrainCircuit size={15} /></span><strong>Money, made clearer.</strong><p>Track the little things. Make room for what matters.</p><NavLink to="/ai-summary">See your monthly review <ArrowUpRight size={12} /></NavLink></div><button className="profile-row" onClick={logout}><div className="profile-avatar">Y</div><div><strong>Your account</strong><span>Sign out securely</span></div><LogOut size={16} /></button></div>
    </aside>
    <main className="main-panel">
      <header className="topbar"><button className="icon-button mobile-menu" aria-label="Open navigation" onClick={() => setOpen(true)}><Menu size={19} /></button><div className="breadcrumb"><span>Workspace</span><i>/</i><strong>{title}</strong></div><div className="topbar-right"><span className="today-label">{new Intl.DateTimeFormat('en-IN', { weekday: 'short', day: 'numeric', month: 'short' }).format(new Date())}</span><span className="topbar-divider" /><span className="online-status"><i /> Connected</span><button className="avatar-small" aria-label="Account menu" onClick={logout}>Y</button></div></header>
      <motion.div className="page-content" key={location.pathname} initial={{ opacity: 0, y: 7 }} animate={{ opacity: 1, y: 0 }} transition={{ duration: .22 }}><div className="page-heading"><div><span className="eyebrow">EXPENSETRACKER <span className="heading-slash">/</span> {title.toUpperCase()}</span><h1>{title}<span className="heading-period">.</span></h1><p>{subtitle}</p></div></div><Outlet /></motion.div>
    </main>
    <nav className="mobile-nav" aria-label="Mobile navigation">{links.filter((l) => ['/','/expenses','/analytics','/ai-summary'].includes(l.to)).map(({ to, label, icon: Icon, end }) => <NavLink key={to} to={to} end={end} className={({ isActive }) => isActive ? 'mobile-nav-item active' : 'mobile-nav-item'}><Icon size={19} /><span>{label === 'Overview' ? 'Home' : label === 'Transactions' ? 'Spend' : label === 'Analytics' ? 'Trends' : 'AI'}</span></NavLink>)}</nav>
  </div>
}
