import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { PieChart, Pie, Cell, Tooltip, ResponsiveContainer, Legend } from 'recharts'
import { fetchDashboard } from './api/dashboard.api'
import SkeletonLoader from '../../shared/components/SkeletonLoader'
import { formatINR } from '../../shared/utils/currency'
import { currentYearMonth } from '../../shared/utils/date'
import type { CategorySummary } from '../../types/api'

const COLORS = [
  '#7c5cfc', '#22d3a1', '#fb923c', '#f43f5e', '#60a5fa',
  '#e879f9', '#34d399', '#fbbf24', '#a78bfa', '#4ade80',
]

const TOOLTIP_STYLE = {
  backgroundColor: '#1e1e30',
  border: '1px solid rgba(255,255,255,0.1)',
  borderRadius: '10px',
  color: '#ebebf5',
  fontSize: '13px',
}

const velocityConfig = {
  ON_TRACK:    { label: 'On Track',    className: 'bg-[rgba(34,211,161,0.1)] text-[#22d3a1] border border-[rgba(34,211,161,0.2)]' },
  AT_RISK:     { label: 'At Risk',     className: 'bg-[rgba(251,146,60,0.1)] text-[#fb923c] border border-[rgba(251,146,60,0.2)]' },
  OVER_BUDGET: { label: 'Over Budget', className: 'bg-[rgba(244,63,94,0.1)] text-[#f43f5e] border border-[rgba(244,63,94,0.2)]' },
}

function VelocityBadge({ velocity }: { velocity: CategorySummary['velocity'] }) {
  const cfg = velocityConfig[velocity]
  return (
    <span className={`text-[10px] px-2 py-0.5 rounded-full font-medium ${cfg.className}`}>
      {cfg.label}
    </span>
  )
}

export default function DashboardPage() {
  const [month, setMonth] = useState('')

  const { data, isLoading, isError } = useQuery({
    queryKey: ['dashboard', month],
    queryFn: () => fetchDashboard(month || undefined),
  })

  const chartData = data?.categories.map((c, i) => ({
    name: c.categoryName,
    value: c.amount,
    color: COLORS[i % COLORS.length],
  })) ?? []

  return (
    <div className="max-w-5xl mx-auto px-4 py-8">
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-xl font-semibold text-[#ebebf5]">Dashboard</h1>
        <input
          type="month"
          value={month || data?.month || currentYearMonth()}
          onChange={(e) => setMonth(e.target.value)}
          className="bg-[#17172a] border border-[rgba(255,255,255,0.1)] rounded-lg px-3 py-1.5 text-sm text-[#ebebf5] focus:outline-none focus:border-[rgba(124,92,252,0.5)] transition-colors"
        />
      </div>

      {isLoading && <SkeletonLoader rows={6} />}
      {isError && (
        <div className="text-center py-16 text-[rgba(235,235,245,0.3)]">
          <p>Failed to load dashboard data.</p>
        </div>
      )}

      {data && (
        <>
          <div className="mb-6 p-6 rounded-2xl border border-[rgba(255,255,255,0.07)] bg-[#17172a]">
            <p className="text-xs font-medium text-[rgba(235,235,245,0.45)] uppercase tracking-wider">Total Spend</p>
            <p className="text-4xl font-bold text-[#ebebf5] mt-2 tracking-tight">{formatINR(data.totalSpend)}</p>
            <p className="text-xs text-[rgba(235,235,245,0.3)] mt-1.5">{data.month}</p>
          </div>

          {chartData.length > 0 && (
            <div className="grid grid-cols-1 lg:grid-cols-2 gap-5 mb-6">
              <div className="p-6 rounded-2xl border border-[rgba(255,255,255,0.07)] bg-[#17172a]">
                <h2 className="text-xs font-medium text-[rgba(235,235,245,0.45)] uppercase tracking-wider mb-5">
                  Spending by Category
                </h2>
                <ResponsiveContainer width="100%" height={240}>
                  <PieChart>
                    <Pie
                      data={chartData}
                      cx="50%"
                      cy="50%"
                      innerRadius={60}
                      outerRadius={100}
                      paddingAngle={2}
                      dataKey="value"
                    >
                      {chartData.map((entry, index) => (
                        <Cell key={index} fill={entry.color} />
                      ))}
                    </Pie>
                    <Tooltip
                      formatter={(value) => formatINR(Number(value))}
                      contentStyle={TOOLTIP_STYLE}
                      itemStyle={{ color: '#ebebf5' }}
                      labelStyle={{ color: 'rgba(235,235,245,0.5)' }}
                    />
                    <Legend
                      wrapperStyle={{ fontSize: '12px', color: 'rgba(235,235,245,0.6)' }}
                    />
                  </PieChart>
                </ResponsiveContainer>
              </div>

              <div className="p-6 rounded-2xl border border-[rgba(255,255,255,0.07)] bg-[#17172a]">
                <h2 className="text-xs font-medium text-[rgba(235,235,245,0.45)] uppercase tracking-wider mb-5">
                  Category Breakdown
                </h2>
                <div className="space-y-4">
                  {data.categories.map((c, i) => (
                    <div key={c.categoryId || i}>
                      <div className="flex items-center justify-between mb-1.5">
                        <div className="flex items-center gap-2">
                          <div
                            className="w-2 h-2 rounded-full flex-shrink-0"
                            style={{ backgroundColor: COLORS[i % COLORS.length] }}
                          />
                          <span className="text-sm text-[rgba(235,235,245,0.8)]">{c.categoryName}</span>
                          <VelocityBadge velocity={c.velocity} />
                        </div>
                        <span className="text-sm font-medium text-[#ebebf5]">{formatINR(c.amount)}</span>
                      </div>
                      {c.budgetLimit && (
                        <div className="ml-4 h-1 bg-[rgba(255,255,255,0.07)] rounded-full overflow-hidden">
                          <div
                            className={`h-full rounded-full transition-all ${
                              c.velocity === 'OVER_BUDGET' ? 'bg-[#f43f5e]' :
                              c.velocity === 'AT_RISK'     ? 'bg-[#fb923c]' : 'bg-[#7c5cfc]'
                            }`}
                            style={{ width: `${Math.min(100, (c.amount / c.budgetLimit) * 100)}%` }}
                          />
                        </div>
                      )}
                    </div>
                  ))}
                </div>
              </div>
            </div>
          )}

          {data.categories.length === 0 && (
            <div className="text-center py-20 text-[rgba(235,235,245,0.25)]">
              <p className="text-lg font-medium">No spending data for {data.month}</p>
              <p className="text-sm mt-1">Upload a bank statement to see your spending breakdown</p>
            </div>
          )}
        </>
      )}
    </div>
  )
}
