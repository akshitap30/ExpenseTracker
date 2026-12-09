import { api } from './client'
import type { Expense, ExpenseInput, ExpenseSummary, SpringPage } from '../types/api'

export const expenseApi = {
  async all() { return (await api.get<Expense[]>('/expenses')).data },
  async page(page = 0, size = 10) { return (await api.get<SpringPage<Expense>>('/expenses/page', { params: { page, size } })).data },
  async summary() { return (await api.get<ExpenseSummary>('/expenses/summary')).data },
  async search(title: string) { return (await api.get<Expense[]>('/expenses/search', { params: { title } })).data },
  async byCategory(category: string) { return (await api.get<Expense[]>('/expenses/category', { params: { category } })).data },
  async create(payload: ExpenseInput) { return (await api.post<Expense>('/expenses', payload)).data },
  async update(id: number, payload: ExpenseInput) { return (await api.put<Expense>(`/expenses/${id}`, payload)).data },
  async remove(id: number) { return api.delete(`/expenses/${id}`) },
  async uploadReceipt(id: number, file: File) {
    const form = new FormData(); form.append('file', file)
    return (await api.post<Expense>(`/expenses/${id}/receipt`, form)).data
  },
  async downloadReceipt(id: number) {
    return (await api.get<Blob>(`/expenses/${id}/receipt`, { responseType: 'blob' })).data
  },
}
