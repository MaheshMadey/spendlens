import { useState } from 'react'
import api from '../../../lib/axios'

export default function LoginPage() {
  const [guestLoading, setGuestLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const handleGuestLogin = async () => {
    setGuestLoading(true)
    setError(null)
    try {
      await api.post('/api/v1/auth/guest')
      window.location.href = '/dashboard'
    } catch {
      setError('Guest login unavailable. Please try again.')
      setGuestLoading(false)
    }
  }

  return (
    <div className="min-h-screen flex flex-col items-center justify-center bg-[#0b0b14] px-4 relative overflow-hidden">
      {/* ambient glow */}
      <div className="absolute top-1/3 left-1/2 -translate-x-1/2 -translate-y-1/2 w-[500px] h-[500px] bg-[#7c5cfc] rounded-full opacity-[0.06] blur-[120px] pointer-events-none" />

      <div className="relative flex flex-col items-center gap-10 w-full max-w-xs">
        {/* logo mark */}
        <div className="flex flex-col items-center gap-3">
          <div className="w-14 h-14 rounded-2xl bg-[rgba(124,92,252,0.12)] border border-[rgba(124,92,252,0.25)] flex items-center justify-center">
            <span className="text-2xl select-none">◎</span>
          </div>
          <div className="flex flex-col items-center gap-1">
            <span className="text-2xl font-semibold tracking-tight text-[#ebebf5]">
              SpendLens
            </span>
            <p className="text-xs text-[rgba(235,235,245,0.35)] text-center">
              AI-powered spending insights
            </p>
          </div>
        </div>

        {/* CTA */}
        <div className="flex flex-col gap-3 w-full">
          <button
            onClick={() => { window.location.href = '/oauth2/authorization/google' }}
            className="w-full py-3 px-6 rounded-xl font-medium text-white text-sm bg-[#7c5cfc] hover:bg-[#8b6dfd] active:bg-[#6b4bfb] transition-all duration-150 shadow-[0_0_32px_rgba(124,92,252,0.28)] hover:shadow-[0_0_42px_rgba(124,92,252,0.38)]"
            aria-label="Continue with Google"
          >
            Continue with Google
          </button>

          <button
            onClick={handleGuestLogin}
            disabled={guestLoading}
            className="w-full py-3 px-6 rounded-xl font-medium text-sm border border-[rgba(235,235,245,0.12)] text-[rgba(235,235,245,0.5)] hover:text-[rgba(235,235,245,0.7)] hover:border-[rgba(235,235,245,0.22)] transition-all duration-150 disabled:opacity-40 disabled:cursor-not-allowed"
            aria-label="Try as Guest"
          >
            {guestLoading ? 'Signing in…' : 'Try as Guest'}
          </button>

          {error && (
            <p className="text-center text-xs text-red-400">{error}</p>
          )}

          <p className="text-center text-[10px] text-[rgba(235,235,245,0.22)] mt-1">
            Guest account includes sample transactions to explore all features
          </p>
        </div>
      </div>
    </div>
  )
}
