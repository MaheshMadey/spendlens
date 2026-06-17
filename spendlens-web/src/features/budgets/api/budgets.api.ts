import api from '../../../lib/axios'
import type { ApiResponse, Budget } from '../../../types/api'

export async function fetchBudgets(): Promise<Budget[]> {
  const res = await api.get<ApiResponse<Budget[]>>('/api/v1/budgets')
  return res.data.data ?? []
}

export async function upsertBudget(data: { categoryId: string; monthlyLimit: number }): Promise<Budget> {
  const res = await api.post<ApiResponse<Budget>>('/api/v1/budgets', data)
  return res.data.data!
}

export async function deleteBudget(id: string): Promise<void> {
  await api.delete(`/api/v1/budgets/${id}`)
}
