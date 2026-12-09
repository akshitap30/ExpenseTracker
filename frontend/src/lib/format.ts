import type { Expense } from '../types/api'

export const money = (value: number) => new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: value % 1 ? 2 : 0 }).format(value || 0)
export const dateLabel = (value: string) => new Intl.DateTimeFormat('en-IN', { day: 'numeric', month: 'short', year: 'numeric' }).format(new Date(`${value}T00:00:00`))
export const currentMonth = () => { const now = new Date(); return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}` }
export const todayInput = () => { const now = new Date(); return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}` }
export const monthKey = (date: Date) => `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}`
export const monthLabel = (month: string) => new Date(`${month}-01T00:00:00`).toLocaleDateString('en-IN', { month: 'long', year: 'numeric' })
export const categoryPalette = ['#a9d6ad', '#d6a67c', '#b8a4d9', '#88aaa8', '#e6cd84', '#c48f9e', '#7794aa', '#c3c6a0']
export function initials(title: string) { return title.trim().split(/\s+/).slice(0, 2).map((part) => part[0]?.toUpperCase()).join('') }
export function startOfMonth(month: string) { return `${month}-01` }
export function categoryTotals(expenses: Expense[]) {
  return Object.entries(expenses.reduce<Record<string, number>>((totals, expense) => { totals[expense.category] = (totals[expense.category] || 0) + expense.amount; return totals }, {})).sort((a, b) => b[1] - a[1])
}
