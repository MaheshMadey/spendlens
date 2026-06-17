import api from '../../../lib/axios'
import type { ApiResponse, Category, UserRule } from '../../../types/api'

export async function fetchCategories(): Promise<Category[]> {
  const res = await api.get<ApiResponse<Category[]>>('/api/v1/categories')
  return res.data.data ?? []
}

export async function fetchUserRules(): Promise<UserRule[]> {
  const res = await api.get<ApiResponse<UserRule[]>>('/api/v1/rules')
  return res.data.data ?? []
}

export async function deleteUserRule(id: string): Promise<void> {
  await api.delete(`/api/v1/rules/${id}`)
}

export async function createUserRule(merchantPattern: string, categoryId: string): Promise<UserRule> {
  const res = await api.post<ApiResponse<UserRule>>('/api/v1/rules', { merchantPattern, categoryId })
  return res.data.data!
}
