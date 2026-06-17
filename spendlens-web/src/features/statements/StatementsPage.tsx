import { useState, useRef, useEffect } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { uploadStatement, fetchStatements, fetchJobStatus, deleteStatement } from './api/statements.api'
import type { ImportJobStatus } from '../../types/api'
import SkeletonLoader from '../../shared/components/SkeletonLoader'
import { formatDate } from '../../shared/utils/date'

export default function StatementsPage() {
  const [uploading, setUploading] = useState(false)
  const [jobStatus, setJobStatus] = useState<ImportJobStatus | null>(null)
  const fileRef = useRef<HTMLInputElement>(null)
  const queryClient = useQueryClient()
  const pollRef = useRef<ReturnType<typeof setInterval> | null>(null)

  const { data: statements, isLoading } = useQuery({
    queryKey: ['statements'],
    queryFn: fetchStatements,
  })

  useEffect(() => {
    return () => {
      if (pollRef.current) clearInterval(pollRef.current)
    }
  }, [])

  const uploadMutation = useMutation({
    mutationFn: (file: File) => uploadStatement(file),
    onSuccess: (data) => {
      startPolling(data.jobId)
    },
    onError: () => {
      setUploading(false)
      setJobStatus(null)
    },
  })

  const deleteMutation = useMutation({
    mutationFn: (id: string) => deleteStatement(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['statements'] })
      queryClient.invalidateQueries({ queryKey: ['dashboard'] })
      queryClient.invalidateQueries({ queryKey: ['transactions'] })
    },
  })

  const startPolling = (id: string) => {
    let attempts = 0
    pollRef.current = setInterval(async () => {
      attempts++
      const status = await fetchJobStatus(id)
      setJobStatus(status)
      if (status.status === 'COMPLETE' || status.status === 'FAILED' || attempts >= 30) {
        clearInterval(pollRef.current!)
        setUploading(false)
        if (status.status === 'COMPLETE') {
          queryClient.invalidateQueries({ queryKey: ['statements'] })
          queryClient.invalidateQueries({ queryKey: ['dashboard'] })
          queryClient.invalidateQueries({ queryKey: ['transactions'] })
        }
      }
    }, 2000)
  }

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0]
    if (!file) return
    setUploading(true)
    setJobStatus(null)
    uploadMutation.mutate(file)
    e.target.value = ''
  }

  const statusColor: Record<string, string> = {
    PENDING:     'text-[rgba(235,235,245,0.4)]',
    PARSING:     'text-[#60a5fa]',
    CLASSIFYING: 'text-[#fb923c]',
    COMPLETE:    'text-[#22d3a1]',
    FAILED:      'text-[#f43f5e]',
  }

  return (
    <div className="max-w-3xl mx-auto px-4 py-8">
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-xl font-semibold text-[#ebebf5]">Statements</h1>
        <button
          onClick={() => fileRef.current?.click()}
          disabled={uploading}
          className="px-4 py-2 bg-[#7c5cfc] hover:bg-[#8b6dfd] text-white rounded-xl text-sm font-medium disabled:opacity-50 transition-all shadow-[0_0_20px_rgba(124,92,252,0.2)] hover:shadow-[0_0_28px_rgba(124,92,252,0.3)]"
        >
          {uploading ? 'Uploading…' : 'Upload Statement'}
        </button>
        <input
          ref={fileRef}
          type="file"
          accept=".pdf,.csv"
          className="hidden"
          onChange={handleFileChange}
        />
      </div>

      {jobStatus && (
        <div className="mb-6 p-4 rounded-2xl border border-[rgba(255,255,255,0.07)] bg-[#17172a]">
          <div className="flex items-center justify-between">
            <span className="text-sm font-medium text-[rgba(235,235,245,0.7)]">Import Status</span>
            <span className={`text-sm font-semibold ${statusColor[jobStatus.status] ?? 'text-[#ebebf5]'}`}>
              {jobStatus.status}
            </span>
          </div>
          {jobStatus.status === 'COMPLETE' && (
            <p className="text-xs text-[rgba(235,235,245,0.4)] mt-1.5">
              {jobStatus.txImported} imported · {jobStatus.txSkipped} skipped
            </p>
          )}
          {jobStatus.status === 'FAILED' && (
            <p className="text-xs text-[#f43f5e] mt-1.5">{jobStatus.errorMessage}</p>
          )}
          {(jobStatus.status === 'PARSING' || jobStatus.status === 'CLASSIFYING') && (
            <div className="mt-3 h-1 bg-[rgba(255,255,255,0.07)] rounded-full overflow-hidden">
              <div className="h-full bg-[#7c5cfc] rounded-full animate-pulse w-2/3" />
            </div>
          )}
        </div>
      )}

      {isLoading && <SkeletonLoader rows={3} />}

      {!isLoading && statements?.length === 0 && (
        <div className="text-center py-20 text-[rgba(235,235,245,0.25)]">
          <p className="text-lg font-medium">No statements yet</p>
          <p className="text-sm mt-1">Upload a PDF or CSV bank statement to get started</p>
        </div>
      )}

      {statements && statements.length > 0 && (
        <div className="space-y-3">
          {statements.map((s) => (
            <div
              key={s.id}
              className="p-4 rounded-2xl border border-[rgba(255,255,255,0.07)] bg-[#17172a] hover:border-[rgba(124,92,252,0.15)] transition-colors"
            >
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-sm font-medium text-[rgba(235,235,245,0.9)]">{s.filename}</p>
                  <p className="text-xs text-[rgba(235,235,245,0.4)] mt-0.5">
                    {s.bankName ?? 'Unknown bank'} ·{' '}
                    {s.periodStart && s.periodEnd
                      ? `${formatDate(s.periodStart)} – ${formatDate(s.periodEnd)}`
                      : 'Period unknown'}
                  </p>
                </div>
                <div className="flex items-center gap-3">
                  <span className="text-xs text-[rgba(235,235,245,0.3)]">{formatDate(s.uploadedAt)}</span>
                  <button
                    onClick={() => {
                      if (confirm(`Delete "${s.filename}"? This will also remove all imported transactions.`)) {
                        deleteMutation.mutate(s.id)
                      }
                    }}
                    disabled={deleteMutation.isPending}
                    className="text-xs text-[rgba(244,63,94,0.5)] hover:text-[#f43f5e] transition-colors disabled:opacity-30"
                  >
                    Delete
                  </button>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}
