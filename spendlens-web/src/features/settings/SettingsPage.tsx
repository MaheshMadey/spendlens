import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { fetchUserRules, deleteUserRule, createUserRule, fetchCategories } from './api/settings.api'
import SkeletonLoader from '../../shared/components/SkeletonLoader'
import { formatDate } from '../../shared/utils/date'

export default function SettingsPage() {
  const queryClient = useQueryClient()
  const [pattern, setPattern] = useState('')
  const [categoryId, setCategoryId] = useState('')
  const [formError, setFormError] = useState<string | null>(null)

  const { data: rules, isLoading } = useQuery({
    queryKey: ['user-rules'],
    queryFn: fetchUserRules,
  })

  const { data: categories } = useQuery({
    queryKey: ['categories'],
    queryFn: fetchCategories,
  })

  const deleteMutation = useMutation({
    mutationFn: deleteUserRule,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['user-rules'] }),
  })

  const createMutation = useMutation({
    mutationFn: ({ merchantPattern, catId }: { merchantPattern: string; catId: string }) =>
      createUserRule(merchantPattern, catId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['user-rules'] })
      setPattern('')
      setCategoryId('')
      setFormError(null)
    },
    onError: () => setFormError('Failed to create rule. Please try again.'),
  })

  const handleCreate = (e: React.FormEvent) => {
    e.preventDefault()
    if (!pattern.trim()) { setFormError('Merchant pattern is required.'); return }
    if (!categoryId) { setFormError('Please select a category.'); return }
    setFormError(null)
    createMutation.mutate({ merchantPattern: pattern.trim(), catId: categoryId })
  }

  return (
    <div className="max-w-2xl mx-auto px-4 py-8">
      <h1 className="text-xl font-semibold text-[#ebebf5] mb-1">Settings</h1>
      <p className="text-sm text-[rgba(235,235,245,0.35)] mb-8">
        Manage your merchant classification rules.
      </p>

      <section className="mb-8">
        <h2 className="text-sm font-semibold text-[rgba(235,235,245,0.6)] mb-4">Add Rule</h2>
        <form onSubmit={handleCreate} className="p-4 rounded-2xl border border-[rgba(255,255,255,0.07)] bg-[#17172a] space-y-3">
          <div className="flex gap-3">
            <input
              type="text"
              placeholder="Merchant pattern (e.g. SWIGGY)"
              value={pattern}
              onChange={(e) => setPattern(e.target.value)}
              className="flex-1 bg-[#0d0d1a] border border-[rgba(255,255,255,0.1)] text-[#ebebf5] rounded-xl px-3 py-2 text-sm placeholder-[rgba(235,235,245,0.25)] focus:outline-none focus:border-[rgba(124,92,252,0.5)] transition-colors"
            />
            <select
              value={categoryId}
              onChange={(e) => setCategoryId(e.target.value)}
              className="bg-[#0d0d1a] border border-[rgba(255,255,255,0.1)] text-[#ebebf5] rounded-xl px-3 py-2 text-sm focus:outline-none focus:border-[rgba(124,92,252,0.5)] transition-colors"
            >
              <option value="">Category</option>
              {categories?.map((c) => (
                <option key={c.id} value={c.id}>{c.name}</option>
              ))}
            </select>
            <button
              type="submit"
              disabled={createMutation.isPending}
              className="px-4 py-2 bg-[#7c5cfc] hover:bg-[#8b6dfd] text-white rounded-xl text-sm font-medium disabled:opacity-50 transition-all"
            >
              {createMutation.isPending ? 'Saving…' : 'Add'}
            </button>
          </div>
          {formError && <p className="text-xs text-[#f43f5e]">{formError}</p>}
        </form>
      </section>

      <section>
        <h2 className="text-sm font-semibold text-[rgba(235,235,245,0.6)] mb-1">Classification Rules</h2>
        <p className="text-xs text-[rgba(235,235,245,0.3)] mb-4">
          Rules override AI classification for matching merchants on future imports.
          Re-categorizing a transaction also creates a rule automatically.
        </p>

        {isLoading && <SkeletonLoader rows={3} />}

        {!isLoading && rules?.length === 0 && (
          <div className="text-center py-12 text-[rgba(235,235,245,0.25)]">
            <p className="text-sm font-medium">No custom rules yet</p>
            <p className="text-xs mt-1">Add a rule above or re-categorize a transaction</p>
          </div>
        )}

        {rules && rules.length > 0 && (
          <div className="space-y-2">
            {rules.map((rule) => (
              <div
                key={rule.id}
                className="p-3.5 rounded-xl border border-[rgba(255,255,255,0.07)] bg-[#17172a] flex items-center justify-between hover:border-[rgba(124,92,252,0.15)] transition-colors"
              >
                <div>
                  <p className="text-sm font-medium text-[rgba(235,235,245,0.9)]">{rule.merchantPattern}</p>
                  <p className="text-xs text-[rgba(235,235,245,0.35)] mt-0.5">
                    → {rule.categoryName} · Added {formatDate(rule.createdAt)}
                  </p>
                </div>
                <button
                  onClick={() => deleteMutation.mutate(rule.id)}
                  disabled={deleteMutation.isPending}
                  className="text-xs text-[rgba(244,63,94,0.45)] hover:text-[#f43f5e] transition-colors ml-4 disabled:opacity-30"
                >
                  Delete
                </button>
              </div>
            ))}
          </div>
        )}
      </section>
    </div>
  )
}
