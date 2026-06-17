import { useState } from 'react'
import { NavLink, useNavigate } from 'react-router-dom'
import { useCurrentUser } from '../../features/auth/hooks/useCurrentUser'
import api from '../../lib/axios'

const NAV_LINKS = [
  { to: '/dashboard', label: 'Dashboard' },
  { to: '/statements', label: 'Statements' },
  { to: '/transactions', label: 'Transactions' },
  { to: '/trends', label: 'Trends' },
  { to: '/budgets', label: 'Budgets' },
  { to: '/subscriptions', label: 'Subscriptions' },
  { to: '/settings', label: 'Settings' },
]

export default function NavBar() {
  const { data: user } = useCurrentUser()
  const navigate = useNavigate()
  const [open, setOpen] = useState(false)

  const handleSignOut = async () => {
    try {
      await api.post('/api/v1/auth/logout')
    } finally {
      navigate('/')
      setOpen(false)
    }
  }

  return (
    <header className="w-full sticky top-0 z-50 border-b border-[rgba(255,255,255,0.07)] bg-[rgba(11,11,20,0.88)] backdrop-blur-xl">
      {/* Top bar */}
      <div className="flex items-center justify-between px-4 sm:px-6 h-14">
        {/* Logo + desktop nav */}
        <div className="flex items-center gap-5">
          <span className="text-base font-semibold tracking-tight text-[#ebebf5]">SpendLens</span>
          <nav className="hidden md:flex items-center gap-0.5">
            {NAV_LINKS.map(({ to, label }) => (
              <NavLink
                key={to}
                to={to}
                className={({ isActive }) =>
                  `px-3 py-1.5 rounded-lg text-sm font-medium transition-all duration-150 ${
                    isActive
                      ? 'bg-[rgba(124,92,252,0.15)] text-[#9e84fd]'
                      : 'text-[rgba(235,235,245,0.45)] hover:text-[rgba(235,235,245,0.85)] hover:bg-[rgba(255,255,255,0.05)]'
                  }`
                }
              >
                {label}
              </NavLink>
            ))}
          </nav>
        </div>

        {/* Right side */}
        <div className="flex items-center gap-2 sm:gap-3">
          {user && (
            <>
              <div
                className="w-7 h-7 sm:w-8 sm:h-8 rounded-full flex items-center justify-center text-white text-xs font-semibold bg-[#7c5cfc] flex-shrink-0"
                aria-hidden="true"
              >
                {(user.displayName ?? user.email).charAt(0).toUpperCase()}
              </div>
              <span className="text-sm font-medium hidden lg:block text-[rgba(235,235,245,0.65)] truncate max-w-[160px]">
                {user.displayName ?? user.email}
              </span>
              <button
                onClick={handleSignOut}
                className="text-xs text-[rgba(235,235,245,0.3)] hover:text-[rgba(235,235,245,0.65)] transition-colors hidden md:block"
              >
                Sign out
              </button>
            </>
          )}

          {/* Hamburger — mobile only */}
          <button
            onClick={() => setOpen((o) => !o)}
            className="md:hidden flex flex-col items-center justify-center w-8 h-8 gap-[5px] rounded-lg hover:bg-[rgba(255,255,255,0.07)] transition-colors"
            aria-label={open ? 'Close menu' : 'Open menu'}
          >
            <span
              className="block w-5 h-[1.5px] bg-[rgba(235,235,245,0.75)] rounded-full transition-all duration-200 origin-center"
              style={{ transform: open ? 'translateY(6.5px) rotate(45deg)' : undefined }}
            />
            <span
              className="block w-5 h-[1.5px] bg-[rgba(235,235,245,0.75)] rounded-full transition-all duration-200"
              style={{ opacity: open ? 0 : 1 }}
            />
            <span
              className="block w-5 h-[1.5px] bg-[rgba(235,235,245,0.75)] rounded-full transition-all duration-200 origin-center"
              style={{ transform: open ? 'translateY(-6.5px) rotate(-45deg)' : undefined }}
            />
          </button>
        </div>
      </div>

      {/* Mobile dropdown menu */}
      {open && (
        <div className="md:hidden border-t border-[rgba(255,255,255,0.07)] bg-[rgba(9,9,18,0.97)] backdrop-blur-xl">
          <nav className="flex flex-col px-3 py-2 gap-0.5">
            {NAV_LINKS.map(({ to, label }) => (
              <NavLink
                key={to}
                to={to}
                onClick={() => setOpen(false)}
                className={({ isActive }) =>
                  `px-4 py-3 rounded-xl text-sm font-medium transition-colors ${
                    isActive
                      ? 'bg-[rgba(124,92,252,0.15)] text-[#9e84fd]'
                      : 'text-[rgba(235,235,245,0.6)] hover:text-[rgba(235,235,245,0.9)] hover:bg-[rgba(255,255,255,0.05)]'
                  }`
                }
              >
                {label}
              </NavLink>
            ))}
          </nav>
          {user && (
            <div className="flex items-center justify-between px-5 py-3.5 border-t border-[rgba(255,255,255,0.07)]">
              <span className="text-sm text-[rgba(235,235,245,0.45)] truncate max-w-[200px]">
                {user.displayName ?? user.email}
              </span>
              <button
                onClick={handleSignOut}
                className="text-xs text-[rgba(235,235,245,0.35)] hover:text-[rgba(235,235,245,0.7)] transition-colors ml-4 flex-shrink-0"
              >
                Sign out
              </button>
            </div>
          )}
        </div>
      )}
    </header>
  )
}
