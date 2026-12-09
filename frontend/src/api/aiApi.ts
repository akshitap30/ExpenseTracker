import { api } from './client'
import type { MonthlySummary } from '../types/api'

export const aiApi = {
  async monthlySummary(month: string) {
    return (await api.get<MonthlySummary>('/api/ai/monthly-summary', { params: { month } })).data
  },
}
