import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { fetchSubscriptions, dismissSubscription } from './api/subscriptions.api'
import SkeletonLoader from '../../shared/components/SkeletonLoader'
import { formatINR } from '../../shared/utils/currency'
import { formatDate } from '../../shared/utils/date'

export default function SubscriptionsPage() {
  const queryClient = useQueryClient()
  const { data: subscriptions, isLoading } = useQuery({
    queryKey: ['subscriptions'],
    queryFn: fetchSubscriptions,
  })

  const dismissMutation = useMutation({
    mutationFn: dismissSubscription,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['subscriptions'] }),
  })

  return (
    <div className="max-w-2xl mx-auto px-4 py-8">
      <h1 className="text-xl font-semibold text-[#ebebf5] mb-1">Detected Subscriptions</h1>
      <p className="text-sm text-[rgba(235,235,245,0.35)] mb-6">
        Recurring charges detected from your transaction history.
      </p>

      {isLoading && <SkeletonLoader rows={4} />}

      {!isLoading && subscriptions?.length === 0 && (
        <div className="text-center py-20 text-[rgba(235,235,245,0.25)]">
          <p className="text-lg font-medium">No subscriptions detected yet</p>
          <p className="text-sm mt-1">Import more statements to detect recurring charges</p>
        </div>
      )}

      {subscriptions && subscriptions.length > 0 && (
        <div className="space-y-3">
          {subscriptions.map((sub) => (
            <div
              key={sub.id}
              className="p-4 rounded-2xl border border-[rgba(255,255,255,0.07)] bg-[#17172a] hover:border-[rgba(124,92,252,0.15)] transition-colors"
            >
              <div className="flex items-start justify-between">
                <div>
                  <p className="text-sm font-medium text-[rgba(235,235,245,0.9)]">{sub.merchantNormalized}</p>
                  <p className="text-xs text-[rgba(235,235,245,0.4)] mt-0.5">
                    {formatINR(sub.amount)}/month
                    {sub.lastChargeDate && ` · Last charged ${formatDate(sub.lastChargeDate)}`}
                  </p>
                  {sub.nextEstimatedDate && (
                    <p className="text-xs text-[#9e84fd] mt-0.5">
                      Next: ~{formatDate(sub.nextEstimatedDate)}
                    </p>
                  )}
                </div>
                <button
                  onClick={() => dismissMutation.mutate(sub.id)}
                  className="text-xs text-[rgba(235,235,245,0.25)] hover:text-[rgba(235,235,245,0.6)] transition-colors ml-4 flex-shrink-0"
                >
                  Dismiss
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}
