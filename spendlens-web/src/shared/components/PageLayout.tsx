import { type ReactNode } from 'react'
import { Navigate } from 'react-router-dom'
import { AxiosError } from 'axios'
import { useCurrentUser } from '../../features/auth/hooks/useCurrentUser'
import NavBar from './NavBar'
import ErrorCard from './ErrorCard'

interface PageLayoutProps {
  children: ReactNode
}

export default function PageLayout({ children }: PageLayoutProps) {
  const { data: user, isLoading, error } = useCurrentUser()

  if (isLoading) {
    return (
      <div className="min-h-screen flex flex-col bg-[#0b0b14]">
        <div className="h-14 bg-[rgba(255,255,255,0.04)] animate-pulse" aria-hidden="true" />
        <main className="flex-1 flex items-center justify-center">
          <div className="w-64 h-6 bg-[rgba(255,255,255,0.06)] rounded-lg animate-pulse" aria-hidden="true" />
        </main>
      </div>
    )
  }

  if (error instanceof AxiosError && error.response?.status === 401) {
    return <Navigate to="/" replace />
  }

  if (error) {
    return (
      <div className="min-h-screen flex items-center justify-center p-6 bg-[#0b0b14]">
        <ErrorCard code="LOAD_ERROR" message="Something went wrong. Please refresh the page." />
      </div>
    )
  }

  if (!user) {
    return <Navigate to="/" replace />
  }

  return (
    <div className="min-h-screen flex flex-col bg-[#0b0b14]">
      <NavBar />
      <main className="flex-1">{children}</main>
    </div>
  )
}
