import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { motion } from 'framer-motion'
import { ArrowRight, ArrowUpRight, CalendarDays, CirclePlus, Clock3, CreditCard, Sparkles, TrendingUp, WalletCards } from 'lucide-react'
import { useMemo, useState } from 'react'
import { Link } from 'react-router-dom'
import { Cell, Pie, PieChart, ResponsiveContainer, Tooltip } from 'recharts'
import { expenseApi } from '../api/expenseApi'
import { errorMessage } from '../api/client'
import { EmptyState, LoadingBlock, PageError } from '../components/States'
import { ExpenseForm } from '../components/ExpenseForm'
import { categoryPalette, categoryTotals, currentMonth, dateLabel, money } from '../lib/format'
import type { ExpenseInput } from '../types/api'

export default function Dashboard() {
  const queryClient = useQueryClient()
  const [formOpen, setFormOpen] = useState(false)
  const [notice, setNotice] = useState('')
  const summary = useQuery({ queryKey: ['expense-summary'], queryFn: expenseApi.summary })
  const expenses = useQuery({ queryKey: ['expenses', 'all'], queryFn: expenseApi.all })
  const add = useMutation({ mutationFn: expenseApi.create, onSuccess: () => { queryClient.invalidateQueries({ queryKey: ['expenses'] }); queryClient.invalidateQueries({ queryKey: ['expense-summary'] }); setFormOpen(false); setNotice('Expense added. Your overview is up to date.'); setTimeout(() => setNotice(''), 3500) } })
  const entries = expenses.data ?? []
  const categories = useMemo(() => categoryTotals(entries), [entries])
  const recent = useMemo(() => [...entries].sort((a, b) => b.date.localeCompare(a.date) || b.id - a.id).slice(0, 5), [entries])
  const total = summary.data?.totalAmount ?? entries.reduce((sum, e) => sum + e.amount, 0)
  const currentMonthTotal = entries.filter((e) => e.date.slice(0, 7) === currentMonth()).reduce((sum, e) => sum + e.amount, 0)
  const maxCategory = categories[0]
  if (summary.isLoading && expenses.isLoading) return <div className="dashboard-loading"><LoadingBlock label="Bringing your finances into focus" /><div className="skeleton-grid"><i/><i/><i/></div><div className="skeleton-wide" /></div>
  if (summary.isError && expenses.isError) return <PageError message={errorMessage(summary.error, 'Unable to load your overview.')} retry={() => { summary.refetch(); expenses.refetch() }} />
  return <>
    {notice && <div className="inline-success" role="status">{notice}</div>}
    {expenses.isError && <PageError message={errorMessage(expenses.error, 'Your transactions could not be loaded.')} retry={() => expenses.refetch()} />}
    <motion.section className="welcome-banner" initial={{ opacity: 0, y: 8 }} animate={{ opacity: 1, y: 0 }}>
      <div className="welcome-copy"><span className="eyebrow light-eyebrow"><i className="eyebrow-dot"/> YOUR MONEY, IN MOTION</span><h2>A good day to know<br />where you stand.</h2><p>Your spending, brought into focus — one decision at a time.</p><button className="button banner-button" onClick={() => setFormOpen(true)}><CirclePlus size={16} /> Add an expense <ArrowRight size={15}/></button></div>
      <div className="banner-art" aria-hidden="true"><div className="art-ring ring-a"/><div className="art-ring ring-b"/><div className="art-orb"><WalletCards size={30}/></div><div className="art-chip chip-top"><TrendingUp size={14}/><span>Mindful momentum</span></div><div className="art-chip chip-bottom"><span className="chip-dot"/> Every detail adds up</div><span className="art-cross cross-one">✳</span><span className="art-cross cross-two">✦</span></div>
      <div className="banner-index">01 <span>/</span> 04</div>
    </motion.section>

    <section className="stats-grid" aria-label="Spending overview">
      <motion.article className="stat-card stat-feature" whileHover={{ y: -3 }}><div className="stat-top"><span>Total tracked</span><span className="stat-icon"><WalletCards size={17}/></span></div><strong className="stat-value">{money(total)}</strong><div className="stat-foot"><span className="stat-foot-label"><CreditCard size={13}/> Across your recorded expenses</span><span className="stat-arrow"><ArrowUpRight size={15}/></span></div><div className="stat-sparkline"><i/><i/><i/><i/><i/><i/><i/><i/><i/><i/><i/><i/></div></motion.article>
      <motion.article className="stat-card" whileHover={{ y: -3 }}><div className="stat-top"><span>This month</span><span className="stat-icon coral-icon"><CalendarDays size={17}/></span></div><strong className="stat-value">{money(currentMonthTotal)}</strong><div className="stat-foot"><span className="stat-foot-label"><span className="neutral-pill">{new Intl.DateTimeFormat('en-IN', { month: 'short' }).format(new Date())}</span> Month to date</span></div><span className="stat-watermark">₹</span></motion.article>
      <motion.article className="stat-card" whileHover={{ y: -3 }}><div className="stat-top"><span>Transactions</span><span className="stat-icon lavender-icon"><Clock3 size={17}/></span></div><strong className="stat-value">{summary.data?.expenseCount ?? entries.length}<small> entries</small></strong><div className="stat-foot"><span className="stat-foot-label"><span className="good-dot"/> {entries.length ? 'Your activity is up to date' : 'Start with one small step'}</span></div><span className="stat-watermark watermark-lines">···</span></motion.article>
    </section>

    <section className="dashboard-grid">
      <article className="surface spending-panel"><div className="section-head"><div><span className="eyebrow">AT A GLANCE</span><h2>Where it goes<span className="heading-period">.</span></h2></div><span className="quiet-period">ALL RECORDED</span></div>
        {expenses.isLoading ? <LoadingBlock label="Mapping your categories"/> : categories.length ? <div className="spending-content"><div className="donut-wrap"><ResponsiveContainer width="100%" height="100%"><PieChart><Pie data={categories.map(([name, value]) => ({ name, value }))} dataKey="value" nameKey="name" innerRadius="68%" outerRadius="91%" paddingAngle={3} stroke="none">{categories.map((item, index) => <Cell key={item[0]} fill={categoryPalette[index % categoryPalette.length]} />)}</Pie><Tooltip formatter={(value) => money(Number(value))} contentStyle={{ background: '#1b211d', border: '1px solid #343e37', borderRadius: 10, color: '#f2f1e9' }} /></PieChart></ResponsiveContainer><div className="donut-center"><strong>{categories.length}</strong><span>categories</span></div></div><div className="category-legend">{categories.slice(0, 5).map(([name, amount], index) => <div className="category-line" key={name}><span className="category-name"><i style={{ background: categoryPalette[index % categoryPalette.length] }}/>{name}</span><strong>{money(amount)}</strong></div>)}{maxCategory && <div className="category-note"><Sparkles size={13}/><span><b>{maxCategory[0]}</b> is your biggest recorded category.</span></div>}</div></div> : <EmptyState title="A blank canvas" detail="Add a few expenses to see where your money tends to go." action={<button className="text-button" onClick={() => setFormOpen(true)}>Add your first expense <ArrowRight size={13}/></button>} />}
        <div className="panel-foot"><span>Based on your recorded transactions</span><Link to="/analytics">Explore analytics <ArrowRight size={13}/></Link></div>
      </article>

      <article className="surface recent-panel"><div className="section-head"><div><span className="eyebrow">THE LITTLE THINGS</span><h2>Recent activity<span className="heading-period">.</span></h2></div><Link className="icon-link" to="/expenses" aria-label="View all transactions"><ArrowUpRight size={17}/></Link></div>
        {expenses.isLoading ? <LoadingBlock label="Finding your latest entries"/> : recent.length ? <div className="recent-list">{recent.map((expense, index) => <div className="recent-row" key={expense.id}><div className={`transaction-monogram monogram-${index % 5}`}>{expense.title.slice(0, 1).toUpperCase()}</div><div className="recent-info"><strong>{expense.title}</strong><span>{expense.category} <i>·</i> {dateLabel(expense.date)}</span></div><strong className="recent-amount">−{money(expense.amount)}</strong></div>)}</div> : <EmptyState title="Nothing here yet" detail="Your first expense will show up here." action={<button className="text-button" onClick={() => setFormOpen(true)}>Add an expense <ArrowRight size={13}/></button>} />}
        <Link className="panel-bottom-link" to="/expenses">See all transactions <ArrowRight size={14}/></Link>
      </article>
    </section>
    <div className="dashboard-bottom-note"><span><Sparkles size={14}/> Clarity compounds.</span><span>Figures reflect transactions recorded in your account.</span><Link to="/ai-summary">Your monthly review <ArrowRight size={12}/></Link></div>
    {formOpen && <ExpenseForm busy={add.isPending} onClose={() => setFormOpen(false)} onSubmit={(values: ExpenseInput) => add.mutate(values)} />}
    {add.isError && <div className="toast-error" role="alert">{errorMessage(add.error, 'Could not save the expense.')}</div>}
  </>
}
