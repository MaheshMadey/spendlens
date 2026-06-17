import { describe, it, expect } from 'vitest'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import LoginPage from '../../../features/auth/components/LoginPage'

describe('LoginPage', () => {
  it('renders the SpendLens wordmark', () => {
    render(<LoginPage />)
    expect(screen.getByText('SpendLens')).toBeInTheDocument()
  })

  it('renders "Continue with Google" button', () => {
    render(<LoginPage />)
    const button = screen.getByRole('button', { name: /continue with google/i })
    expect(button).toBeInTheDocument()
  })

  it('redirects to /api/v1/auth/google on button click', async () => {
    // Capture window.location.href assignment
    const original = window.location.href
    Object.defineProperty(window, 'location', {
      writable: true,
      value: { href: original },
    })

    render(<LoginPage />)
    const button = screen.getByRole('button', { name: /continue with google/i })
    await userEvent.click(button)

    expect(window.location.href).toBe('/api/v1/auth/google')
  })
})
