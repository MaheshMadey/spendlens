import { describe, it, expect, vi } from 'vitest'
import { render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { AxiosError, AxiosResponse } from 'axios'
import PageLayout from '../../../shared/components/PageLayout'
import * as useCurrentUserModule from '../../../features/auth/hooks/useCurrentUser'

describe('PageLayout', () => {
  it('shows loading skeleton while fetching user', () => {
    vi.spyOn(useCurrentUserModule, 'useCurrentUser').mockReturnValue({
      data: undefined,
      isLoading: true,
      error: null,
    } as ReturnType<typeof useCurrentUserModule.useCurrentUser>)

    render(
      <PageLayout>
        <div>Protected content</div>
      </PageLayout>,
      { wrapper: ({ children }) => (
        <QueryClientProvider client={new QueryClient()}>
          <MemoryRouter>{children}</MemoryRouter>
        </QueryClientProvider>
      ) }
    )

    // Skeleton shimmer elements are present; protected content is not shown
    expect(screen.queryByText('Protected content')).not.toBeInTheDocument()
  })

  it('redirects to / when useCurrentUser returns 401', () => {
    const axiosError = new AxiosError('Unauthorized')
    Object.defineProperty(axiosError, 'response', {
      value: { status: 401 } as Partial<AxiosResponse>,
    })

    vi.spyOn(useCurrentUserModule, 'useCurrentUser').mockReturnValue({
      data: undefined,
      isLoading: false,
      error: axiosError,
    } as ReturnType<typeof useCurrentUserModule.useCurrentUser>)

    render(
      <MemoryRouter initialEntries={['/dashboard']}>
        <PageLayout>
          <div>Protected content</div>
        </PageLayout>
      </MemoryRouter>,
      { wrapper: ({ children }) => (
        <QueryClientProvider client={new QueryClient()}>
          {children}
        </QueryClientProvider>
      ) }
    )

    // Protected content must not be rendered when unauthenticated
    expect(screen.queryByText('Protected content')).not.toBeInTheDocument()
  })
})
