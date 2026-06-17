import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { fetchBudgets, upsertBudget, deleteBudget } from './api/budgets.api'
import { fetchCategories } from '../settings/api/settings.api'
import SkeletonLoader from '../../shared/components/SkeletonLoader'
import { formatINR } from '../../shared/utils/currency'

export default function BudgetsPage() {
  const queryClient = useQueryClient()
  const [showForm, setShowForm] = useState(false)
  const [selectedCategoryId, setSelectedCategoryId] = useState('')
  const [limit, setLimit] = useState('')

  const { data: budgets, isLoading } = useQuery({ queryKey: ['budgets'], queryFn: fetchBudgets })
  const { data: categories } = useQuery({ queryKey: ['categories'], queryFn: fetchCategories })

  const createMutation = useMutation({
    mutationFn: () => upsertBudget({ categoryId: selectedCategoryId, monthlyLimit: parseFloat(limit) }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['budgets'] })
      setShowForm(false)
      setSelectedCategoryId('')
      setLimit('')
    },
  })

  const deleteMutation = useMutation({
    mutationFn: deleteBudget,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['budgets'] }),
  })

  const inputClass = 'w-full bg-[#0d0d1a] border border-[rgba(255,255,255,0.1)] rounded-xl px-3 py-2 text-sm text-[#ebebf5] focus:outline-none focus:border-[rgba(124,92,252,0.5)] transition-colors placeholder:text-[rgba(235,235,245,0.2)]'

  return (
    <div className="max-w-2xl mx-auto px-4 py-8">
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-xl font-semibold text-[#ebebf5]">Budgets</h1>
        <button
          onClick={() => setShowForm(true)}
          className="px-4 py-2 bg-[#7c5cfc] hover:bg-[#8b6dfd] text-white rounded-xl text-sm font-medium transition-all shadow-[0_0_20px_rgba(124,92,252,0.2)] hover:shadow-[0_0_28px_rgba(124,92,252,0.3)]"
        >
          Set Budget
        </button>
      </div>

      {showForm && (
        <div className="mb-6 p-5 rounded-2xl border border-[rgba(255,255,255,0.07)] bg-[#17172a]">
          <h2 className="text-sm font-medium text-[rgba(235,235,245,0.7)] mb-4">New Budget</h2>
          <div className="space-y-3">
            <select
              value={selectedCategoryId}
              onChange={(e) => setSelectedCategoryId(e.target.value)}
              className={inputClass}
            >
              <option value="">Select category</option>
              {categories?.map((c) => (
                <option key={c.id} value={c.id}>{c.name}</option>
              ))}
            </select>
            <input
              type="number"
              placeholder="Monthly limit (₹)"
              value={limit}
              onChange={(e) => setLimit(e.target.value)}
              className={inputClass}
            />
            <div className="flex gap-2 pt-1">
              <button
                onClick={() => createMutation.mutate()}
                disabled={!selectedCategoryId || !limit}
                className="px-4 py-2 bg-[#7c5cfc] hover:bg-[#8b6dfd] text-white rounded-xl text-sm font-medium disabled:opacity-40 transition-colors"
              >
                Save
              </button>
              <button
                onClick={() => setShowForm(false)}
                className="px-4 py-2 border border-[rgba(255,255,255,0.1)] text-[rgba(235,235,245,0.6)] rounded-xl text-sm hover:bg-[rgba(255,255,255,0.05)] transition-colors"
              >
                Cancel
              </button>
            </div>
          </div>
        </div>
      )}

      {isLoading && <SkeletonLoader rows={4} />}

      {!isLoading && budgets?.length === 0 && (
        <div className="text-center py-20 text-[rgba(235,235,245,0.25)]">
          <p className="text-lg font-medium">No budgets set</p>
          <p className="text-sm mt-1">Set monthly limits for each spending category</p>
        </div>
      )}

      {budgets && budgets.length > 0 && (
        <div className="space-y-3">
          {budgets.map((b) => (
            <div
              key={b.id}
              className="p-4 rounded-2xl border border-[rgba(255,255,255,0.07)] bg-[#17172a] flex items-center justify-between hover:border-[rgba(124,92,252,0.15)] transition-colors"
            >
              <div>
                <p className="text-sm font-medium text-[rgba(235,235,245,0.9)]">{b.categoryName}</p>
                <p className="text-xs text-[rgba(235,235,245,0.4)] mt-0.5">
                  Monthly limit: {formatINR(b.monthlyLimit)}
                </p>
              </div>
              <button
                onClick={() => deleteMutation.mutate(b.id)}
                className="text-xs text-[rgba(244,63,94,0.45)] hover:text-[#f43f5e] transition-colors"
              >
                Remove
              </button>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}
