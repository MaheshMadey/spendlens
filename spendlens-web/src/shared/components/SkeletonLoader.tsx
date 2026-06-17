interface Props {
  rows?: number
  className?: string
}

export default function SkeletonLoader({ rows = 4, className = '' }: Props) {
  return (
    <div className={`space-y-3 ${className}`}>
      {Array.from({ length: rows }).map((_, i) => (
        <div
          key={i}
          className="h-14 rounded-xl bg-[rgba(255,255,255,0.04)] overflow-hidden relative"
        >
          <div
            className="absolute inset-0 bg-gradient-to-r from-transparent via-[rgba(255,255,255,0.06)] to-transparent"
            style={{ animation: 'shimmer 1.6s ease-in-out infinite' }}
          />
        </div>
      ))}
    </div>
  )
}
