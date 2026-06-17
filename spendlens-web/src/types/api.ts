export interface ApiResponse<T> {
  data: T | null
  error: {
    code: string
    message: string
    details: Record<string, unknown>
  } | null
  meta: Record<string, unknown>
}

export interface UserProfile {
  id: string
  email: string
  displayName: string | null
  createdAt: string
}

export interface Category {
  id: string
  name: string
  icon: string | null
}

export interface StatementItem {
  id: string
  filename: string
  bankName: string | null
  fileType: string
  periodStart: string | null
  periodEnd: string | null
  uploadedAt: string
}

export interface UploadResponse {
  jobId: string
  statementId: string
}

export interface ImportJobStatus {
  id: string
  status: 'PENDING' | 'PARSING' | 'CLASSIFYING' | 'COMPLETE' | 'FAILED'
  errorCode: string | null
  errorMessage: string | null
  txTotal: number | null
  txImported: number | null
  txSkipped: number | null
}

export interface Transaction {
  id: string
  txDate: string
  amount: number
  txType: 'DEBIT' | 'CREDIT'
  description: string
  merchantNormalized: string | null
  categoryId: string | null
  categoryName: string | null
  isManualOverride: boolean
}

export interface PageResponse<T> {
  content: T[]
  totalElements: number
  totalPages: number
  number: number
  size: number
}

export interface Budget {
  id: string
  categoryId: string
  categoryName: string
  monthlyLimit: number
  createdAt: string
  updatedAt: string
}

export interface Subscription {
  id: string
  merchantNormalized: string
  amount: number
  lastChargeDate: string | null
  nextEstimatedDate: string | null
  isDismissed: boolean
}

export interface CategorySummary {
  categoryId: string
  categoryName: string
  amount: number
  percentage: number
  budgetLimit: number | null
  velocity: 'ON_TRACK' | 'AT_RISK' | 'OVER_BUDGET'
}

export interface DashboardData {
  month: string
  totalSpend: number
  categories: CategorySummary[]
}

export interface TrendData {
  months: string[]
  series: Array<{
    categoryName: string
    amounts: number[]
  }>
}

export interface UserRule {
  id: string
  merchantPattern: string
  categoryId: string
  categoryName: string
  createdAt: string
}
