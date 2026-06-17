import api from '../../../lib/axios'
import type { ApiResponse, DashboardData, TrendData } from '../../../types/api'

export async function fetchDashboard(month?: string): Promise<DashboardData> {
  const params = month ? { month } : {}
  const res = await api.get<ApiResponse<DashboardData>>('/api/v1/dashboard', { params })
  return res.data.data!
}

export async function fetchTrends(months = 6): Promise<TrendData> {
  const res = await api.get<ApiResponse<TrendData>>('/api/v1/trends', { params: { months } })
  return res.data.data!
}
