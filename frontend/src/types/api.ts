export type Expense = {
  id: number
  title: string
  amount: number
  category: string
  date: string
  description: string | null
  receiptPath: string | null
}

export type ExpenseInput = {
  title: string
  amount: number
  category: string
  date: string
  description?: string
}

export type ExpenseSummary = { totalAmount: number; expenseCount: number }
export type SpringPage<T> = {
  content: T[]
  totalElements: number
  totalPages: number
  number: number
  size: number
  first: boolean
  last: boolean
}

export type MonthlySummary = {
  month: string
  totalSpent: number
  topCategory: string
  insights: string[]
  suggestions: string[]
  categoryBreakdown: Record<string, number>
  aiGenerated: boolean
  summaryStatus: 'AI_GENERATED' | 'AI_UNAVAILABLE' | 'NO_EXPENSES' | string
}

export type ApiErrorBody = { timestamp?: string; status?: number; error?: string; message?: string; path?: string }
