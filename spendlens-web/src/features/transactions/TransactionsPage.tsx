import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { fetchTransactions, overrideCategory } from './api/transactions.api'
import { fetchCategories } from '../settings/api/settings.api'
import type { Transaction } from '../../types/api'
import SkeletonLoader from '../../shared/components/SkeletonLoader'
import { formatINR } from '../../shared/utils/currency'
import { formatDate } from '../../shared/utils/date'

export default function TransactionsPage() {
  const [page, setPage] = useState(0)
  const [overriding, setOverriding] = useState<string | null>(null)
  const queryClient = useQueryClient()

  const { data, isLoading, isError } = useQuery({
    queryKey: ['transactions', page],
    queryFn: () => fetchTransactions({ page, size: 50 }),
  })

  const { data: categories } = useQuery({
    queryKey: ['categories'],
    queryFn: fetchCategories,
  })

  const overrideMutation = useMutation({
    mutationFn: ({ txId, categoryId }: { txId: string; categoryId: string }) =>
      overrideCategory(txId, categoryId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['transactions'] })
      queryClient.invalidateQueries({ queryKey: ['dashboard'] })
      setOverriding(null)
    },
  })

  const transactions: Transaction[] = data?.content ?? []

  return (
    <div className="max-w-4xl mx-auto px-4 py-8">
      <h1 className="text-xl font-semibold text-[#ebebf5] mb-6">Transactions</h1>

      {isLoading && <SkeletonLoader rows={8} />}

      {isError && (
        <div className="text-center py-16 rounded-2xl border border-[rgba(244,63,94,0.15)] bg-[rgba(244,63,94,0.05)]">
          <p className="text-sm text-[#f43f5e]">Failed to load transactions. Please try refreshing.</p>
        </div>
      )}

      {!isLoading && !isError && transactions.length === 0 && (
        <div className="text-center py-20 text-[rgba(235,235,245,0.25)]">
          <p className="text-lg font-medium">No transactions yet</p>
          <p className="text-sm mt-1">Upload a bank statement to import transactions</p>
        </div>
      )}

      {!isError && transactions.length > 0 && (
        <>
          <div className="rounded-2xl border border-[rgba(255,255,255,0.07)] bg-[#17172a] overflow-hidden">
            <table className="w-full text-sm">
              <thead className="border-b border-[rgba(255,255,255,0.07)] bg-[rgba(0,0,0,0.2)]">
                <tr>
                  <th className="px-4 py-3 text-left text-[10px] font-semibold text-[rgba(235,235,245,0.35)] uppercase tracking-wider">Date</th>
                  <th className="px-4 py-3 text-left text-[10px] font-semibold text-[rgba(235,235,245,0.35)] uppercase tracking-wider">Merchant</th>
                  <th className="px-4 py-3 text-left text-[10px] font-semibold text-[rgba(235,235,245,0.35)] uppercase tracking-wider">Category</th>
                  <th className="px-4 py-3 text-right text-[10px] font-semibold text-[rgba(235,235,245,0.35)] uppercase tracking-wider">Amount</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-[rgba(255,255,255,0.04)]">
                {transactions.map((tx) => (
                  <tr key={tx.id} className="hover:bg-[rgba(255,255,255,0.025)] transition-colors">
                    <td className="px-4 py-3 text-[rgba(235,235,245,0.45)] text-xs">{formatDate(tx.txDate)}</td>
                    <td className="px-4 py-3 text-[rgba(235,235,245,0.85)] max-w-xs truncate">
                      {tx.merchantNormalized ?? tx.description}
                    </td>
                    <td className="px-4 py-3">
                      {overriding === tx.id ? (
                        <select
                          className="text-xs bg-[#0d0d1a] border border-[rgba(255,255,255,0.12)] text-[#ebebf5] rounded-lg px-2 py-1 focus:outline-none focus:border-[rgba(124,92,252,0.5)]"
                          defaultValue={tx.categoryId ?? ''}
                          onChange={(e) => {
                            overrideMutation.mutate({ txId: tx.id, categoryId: e.target.value })
                          }}
                          onBlur={() => setOverriding(null)}
                          autoFocus
                        >
                          <option value="">— Pick category —</option>
                          {categories?.map((c) => (
                            <option key={c.id} value={c.id}>{c.name}</option>
                          ))}
                        </select>
                      ) : (
                        <button
                          onClick={() => setOverriding(tx.id)}
                          className={`text-[11px] px-2.5 py-0.5 rounded-full font-medium transition-colors ${
                            tx.categoryName
                              ? 'bg-[rgba(124,92,252,0.12)] text-[#9e84fd] border border-[rgba(124,92,252,0.2)] hover:bg-[rgba(124,92,252,0.2)]'
                              : 'bg-[rgba(255,255,255,0.05)] text-[rgba(235,235,245,0.35)] border border-[rgba(255,255,255,0.07)] hover:bg-[rgba(255,255,255,0.08)]'
                          }`}
                        >
                          {tx.categoryName ?? 'Uncategorized'}
                          {tx.isManualOverride && ' ✎'}
                        </button>
                      )}
                    </td>
                    <td className={`px-4 py-3 text-right font-medium ${
                      tx.txType === 'CREDIT' ? 'text-[#22d3a1]' : 'text-[#ebebf5]'
                    }`}>
                      {tx.txType === 'CREDIT' ? '+' : ''}{formatINR(tx.amount)}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          {data && data.totalPages > 1 && (
            <div className="flex items-center justify-between mt-4">
              <button
                onClick={() => setPage((p) => Math.max(0, p - 1))}
                disabled={page === 0}
                className="px-3 py-1.5 text-sm border border-[rgba(255,255,255,0.1)] text-[rgba(235,235,245,0.7)] rounded-lg disabled:opacity-30 hover:bg-[rgba(255,255,255,0.05)] transition-colors"
              >
                Previous
              </button>
              <span className="text-sm text-[rgba(235,235,245,0.35)]">
                Page {page + 1} of {data.totalPages}
              </span>
              <button
                onClick={() => setPage((p) => p + 1)}
                disabled={page + 1 >= data.totalPages}
                className="px-3 py-1.5 text-sm border border-[rgba(255,255,255,0.1)] text-[rgba(235,235,245,0.7)] rounded-lg disabled:opacity-30 hover:bg-[rgba(255,255,255,0.05)] transition-colors"
              >
                Next
              </button>
            </div>
          )}
        </>
      )}
    </div>
  )
}
