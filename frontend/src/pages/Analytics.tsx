import { useQuery } from '@tanstack/react-query'
import { ArrowUpRight, ChartNoAxesColumnIncreasing, CircleHelp, Info, Sparkles } from 'lucide-react'
import { useMemo } from 'react'
import { Link } from 'react-router-dom'
import { Bar, BarChart, CartesianGrid, Cell, Pie, PieChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import { expenseApi } from '../api/expenseApi'
import { errorMessage } from '../api/client'
import { EmptyState, LoadingBlock, PageError } from '../components/States'
import { categoryPalette, categoryTotals, currentMonth, monthKey, money } from '../lib/format'

export default function Analytics() {
  const expenses = useQuery({ queryKey: ['expenses', 'all'], queryFn: expenseApi.all })
  const data = expenses.data ?? []
  const categories = useMemo(() => categoryTotals(data), [data])
  const months = useMemo(() => {
    const now = new Date()
    const keys = Array.from({ length: 6 }, (_, i) => monthKey(new Date(now.getFullYear(), now.getMonth() - (5 - i), 1)))
    return keys.map((key) => ({ month: new Date(`${key}-01T00:00:00`).toLocaleDateString('en-IN', { month: 'short' }), total: data.filter((e) => e.date.slice(0, 7) === key).reduce((sum, e) => sum + e.amount, 0) }))
  }, [data])
  const thisMonth = data.filter((e) => e.date.slice(0, 7) === currentMonth()).reduce((sum, e) => sum + e.amount, 0)
  const largest = categories[0]
  if (expenses.isLoading) return <div className="analytics-loading"><LoadingBlock label="Finding patterns in your spending"/><div className="skeleton-grid"><i/><i/><i/></div></div>
  if (expenses.isError) return <PageError message={errorMessage(expenses.error, 'Unable to load analytics.')} retry={() => expenses.refetch()} />
  if (!data.length) return <section className="surface analytics-empty"><EmptyState title="Your next insight starts here" detail="Once you have a few transactions, your spending patterns will come into view." /></section>
  return <>
    <div className="analytics-banner"><div className="analytics-banner-icon"><ChartNoAxesColumnIncreasing size={22}/></div><div><span className="eyebrow light-eyebrow">THE BIGGER PICTURE</span><h2>Patterns, not pressure.</h2><p>Explore the numbers you’ve recorded, without the noise.</p></div><div className="analytics-banner-stat"><span>THIS MONTH</span><strong>{money(thisMonth)}</strong></div></div>
    <div className="analytics-kpis"><article className="surface mini-kpi"><span>Total recorded</span><strong>{money(data.reduce((sum, e) => sum + e.amount, 0))}</strong><small>Across {data.length} transactions</small></article><article className="surface mini-kpi"><span>Largest category</span><strong>{largest?.[0] ?? '—'}</strong><small>{largest ? `${money(largest[1])} recorded` : 'No category data'}</small></article><article className="surface mini-kpi"><span>Average entry</span><strong>{money(data.reduce((sum, e) => sum + e.amount, 0) / data.length)}</strong><small>A simple account average</small></article></div>
    <div className="analytics-grid"><section className="surface chart-panel"><div className="section-head"><div><span className="eyebrow">LAST SIX MONTHS</span><h2>Monthly rhythm<span className="heading-period">.</span></h2></div><span className="chart-badge"><i/> RECORDED</span></div><div className="bar-chart-wrap"><ResponsiveContainer width="100%" height="100%"><BarChart data={months} margin={{ top: 12, right: 2, left: -16, bottom: 0 }}><CartesianGrid stroke="#303831" vertical={false} strokeDasharray="3 5"/><XAxis dataKey="month" axisLine={false} tickLine={false} tick={{ fill: '#8c978e', fontSize: 11 }} dy={11}/><YAxis axisLine={false} tickLine={false} tick={{ fill: '#8c978e', fontSize: 10 }} tickFormatter={(v) => v >= 1000 ? `₹${v / 1000}k` : `₹${v}`}/><Tooltip formatter={(v) => money(Number(v))} contentStyle={{ background: '#1b211d', border: '1px solid #343e37', borderRadius: 10, color: '#f2f1e9' }}/><Bar dataKey="total" fill="#a9d6ad" radius={[5, 5, 1, 1]} maxBarSize={36}/></BarChart></ResponsiveContainer></div><div className="chart-disclaimer"><Info size={13}/> Months with no recorded entries appear as zero.</div></section>
      <section className="surface chart-panel category-chart-panel"><div className="section-head"><div><span className="eyebrow">BY CATEGORY</span><h2>Where it goes<span className="heading-period">.</span></h2></div><span className="chart-count">{categories.length} groups</span></div><div className="analytics-donut"><ResponsiveContainer width="100%" height="100%"><PieChart><Pie data={categories.map(([name, value]) => ({ name, value }))} dataKey="value" nameKey="name" innerRadius="62%" outerRadius="88%" paddingAngle={3} stroke="none">{categories.map((_, i) => <Cell key={i} fill={categoryPalette[i % categoryPalette.length]}/>)}</Pie><Tooltip formatter={(v) => money(Number(v))} contentStyle={{ background: '#1b211d', border: '1px solid #343e37', borderRadius: 10, color: '#f2f1e9' }}/></PieChart></ResponsiveContainer><div className="analytics-donut-center"><Sparkles size={16}/><span>YOUR<br/>RECORDS</span></div></div><div className="analytics-legend">{categories.map(([name, amount], i) => <div key={name}><span><i style={{ background: categoryPalette[i % categoryPalette.length] }}/>{name}</span><strong>{money(amount)}</strong></div>)}</div></section></div>
    <section className="surface insight-strip"><div className="insight-strip-mark"><CircleHelp size={17}/></div><div><strong>A note on these numbers</strong><p>Charts are calculated from the expenses currently returned by your account. The backend does not provide date comparison or analytics endpoints yet.</p></div><Link to="/ai-summary">Explore AI review <ArrowUpRight size={13}/></Link></section>
  </>
}
