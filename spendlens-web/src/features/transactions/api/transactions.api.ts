import api from '../../../lib/axios'
import type { ApiResponse, Transaction, PageResponse } from '../../../types/api'

export async function fetchTransactions(params: {
  page?: number
  size?: number
  from?: string
  to?: string
}): Promise<PageResponse<Transaction>> {
  const res = await api.get<ApiResponse<PageResponse<Transaction>>>('/api/v1/transactions', { params })
  return res.data.data!
}

export async function overrideCategory(txId: string, categoryId: string): Promise<Transaction> {
  const res = await api.patch<ApiResponse<Transaction>>(`/api/v1/transactions/${txId}/category`, { categoryId })
  return res.data.data!
}

export async function bulkCategorize(transactionIds: string[], categoryId: string): Promise<void> {
  await api.post('/api/v1/transactions/bulk-categorize', { transactionIds, categoryId })
}
