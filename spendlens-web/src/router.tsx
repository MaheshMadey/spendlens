import { createBrowserRouter } from 'react-router-dom'
import LoginPage from './features/auth/components/LoginPage'
import PageLayout from './shared/components/PageLayout'
import DashboardPage from './features/dashboard/DashboardPage'
import StatementsPage from './features/statements/StatementsPage'
import TransactionsPage from './features/transactions/TransactionsPage'
import BudgetsPage from './features/budgets/BudgetsPage'
import SubscriptionsPage from './features/subscriptions/SubscriptionsPage'
import TrendsPage from './features/trends/TrendsPage'
import SettingsPage from './features/settings/SettingsPage'

const router = createBrowserRouter([
  {
    path: '/',
    element: <LoginPage />,
  },
  {
    path: '/dashboard',
    element: <PageLayout><DashboardPage /></PageLayout>,
  },
  {
    path: '/statements',
    element: <PageLayout><StatementsPage /></PageLayout>,
  },
  {
    path: '/transactions',
    element: <PageLayout><TransactionsPage /></PageLayout>,
  },
  {
    path: '/budgets',
    element: <PageLayout><BudgetsPage /></PageLayout>,
  },
  {
    path: '/subscriptions',
    element: <PageLayout><SubscriptionsPage /></PageLayout>,
  },
  {
    path: '/trends',
    element: <PageLayout><TrendsPage /></PageLayout>,
  },
  {
    path: '/settings',
    element: <PageLayout><SettingsPage /></PageLayout>,
  },
])

export default router
