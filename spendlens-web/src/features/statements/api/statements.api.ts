import api from '../../../lib/axios'
import type { ApiResponse, StatementItem, UploadResponse, ImportJobStatus } from '../../../types/api'

export async function uploadStatement(file: File): Promise<UploadResponse> {
  const form = new FormData()
  form.append('file', file)
  const res = await api.post<ApiResponse<UploadResponse>>('/api/v1/statements', form, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })
  return res.data.data!
}

export async function fetchStatements(): Promise<StatementItem[]> {
  const res = await api.get<ApiResponse<StatementItem[]>>('/api/v1/statements')
  return res.data.data ?? []
}

export async function fetchJobStatus(jobId: string): Promise<ImportJobStatus> {
  const res = await api.get<ApiResponse<ImportJobStatus>>(`/api/v1/statements/jobs/${jobId}`)
  return res.data.data!
}

export async function deleteStatement(statementId: string): Promise<void> {
  await api.delete(`/api/v1/statements/${statementId}`)
}
