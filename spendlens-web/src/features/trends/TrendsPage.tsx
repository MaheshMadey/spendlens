import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import {
  LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip,
  Legend, ResponsiveContainer
} from 'recharts'
import { fetchTrends } from '../dashboard/api/dashboard.api'
import SkeletonLoader from '../../shared/components/SkeletonLoader'
import { formatINR } from '../../shared/utils/currency'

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

export default function TrendsPage() {
  const [months, setMonths] = useState(6)

  const { data, isLoading } = useQuery({
    queryKey: ['trends', months],
    queryFn: () => fetchTrends(months),
  })

  const chartData = data?.months.map((month, i) => {
    const point: Record<string, string | number> = { month }
    data.series.forEach((s) => {
      point[s.categoryName] = s.amounts[i]
    })
    return point
  }) ?? []

  return (
    <div className="max-w-5xl mx-auto px-4 py-8">
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-xl font-semibold text-[#ebebf5]">Spending Trends</h1>
        <select
          value={months}
          onChange={(e) => setMonths(Number(e.target.value))}
          className="bg-[#17172a] border border-[rgba(255,255,255,0.1)] rounded-lg px-3 py-1.5 text-sm text-[#ebebf5] focus:outline-none focus:border-[rgba(124,92,252,0.5)] transition-colors"
        >
          <option value={3}>Last 3 months</option>
          <option value={6}>Last 6 months</option>
          <option value={12}>Last 12 months</option>
        </select>
      </div>

      {isLoading && <SkeletonLoader rows={6} />}

      {!isLoading && (!data || data.series.length === 0) && (
        <div className="text-center py-20 text-[rgba(235,235,245,0.25)]">
          <p className="text-lg font-medium">No trend data yet</p>
          <p className="text-sm mt-1">Import multiple months of statements to see trends</p>
        </div>
      )}

      {data && data.series.length > 0 && (
        <div className="p-6 rounded-2xl border border-[rgba(255,255,255,0.07)] bg-[#17172a]">
          <ResponsiveContainer width="100%" height={400}>
            <LineChart data={chartData} margin={{ top: 5, right: 30, left: 20, bottom: 5 }}>
              <CartesianGrid strokeDasharray="3 3" stroke="rgba(255,255,255,0.06)" />
              <XAxis
                dataKey="month"
                tick={{ fontSize: 12, fill: 'rgba(235,235,245,0.4)' }}
                axisLine={{ stroke: 'rgba(255,255,255,0.08)' }}
                tickLine={false}
              />
              <YAxis
                tickFormatter={(v) => formatINR(v)}
                tick={{ fontSize: 11, fill: 'rgba(235,235,245,0.4)' }}
                axisLine={false}
                tickLine={false}
              />
              <Tooltip
                formatter={(value) => formatINR(Number(value))}
                contentStyle={TOOLTIP_STYLE}
                itemStyle={{ color: '#ebebf5' }}
                labelStyle={{ color: 'rgba(235,235,245,0.5)' }}
              />
              <Legend wrapperStyle={{ fontSize: '12px', color: 'rgba(235,235,245,0.6)' }} />
              {data.series.map((s, i) => (
                <Line
                  key={s.categoryName}
                  type="monotone"
                  dataKey={s.categoryName}
                  stroke={COLORS[i % COLORS.length]}
                  strokeWidth={2}
                  dot={false}
                  activeDot={{ r: 4, strokeWidth: 0 }}
                />
              ))}
            </LineChart>
          </ResponsiveContainer>
        </div>
      )}
    </div>
  )
}
