import api from '../../../lib/axios'
import type { ApiResponse, Subscription } from '../../../types/api'

export async function fetchSubscriptions(): Promise<Subscription[]> {
  const res = await api.get<ApiResponse<Subscription[]>>('/api/v1/subscriptions')
  return res.data.data ?? []
}

export async function dismissSubscription(id: string): Promise<void> {
  await api.post(`/api/v1/subscriptions/${id}/dismiss`)
}
