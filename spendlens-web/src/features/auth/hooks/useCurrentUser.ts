import { useQuery } from '@tanstack/react-query'
import { AxiosError } from 'axios'
import api from '../../../lib/axios'
import type { ApiResponse, UserProfile } from '../../../types/api'

const CURRENT_USER_QUERY_KEY = ['currentUser'] as const

async function fetchCurrentUser(): Promise<UserProfile> {
  const response = await api.get<ApiResponse<UserProfile>>('/api/v1/auth/me')
  const { data, error } = response.data

  if (error || !data) {
    throw new Error(error?.message ?? 'Authentication required')
  }

  return data
}

/**
 * Fetches the currently authenticated user.
 * Returns undefined while loading.
 * Returns null / throws if 401 (unauthenticated).
 *
 * AC-3: JWT is never exposed in JS — it lives in the httpOnly cookie only.
 */
export function useCurrentUser() {
  return useQuery<UserProfile, AxiosError>({
    queryKey: CURRENT_USER_QUERY_KEY,
    queryFn: fetchCurrentUser,
    retry: (failureCount, error) => {
      // Do not retry on 401 — user is simply not authenticated
      if (error?.response?.status === 401) return false
      return failureCount < 1
    },
  })
}

export { CURRENT_USER_QUERY_KEY }
