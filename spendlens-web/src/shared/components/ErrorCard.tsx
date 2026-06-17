interface ErrorCardProps {
  code?: string
  message: string
}

/**
 * Standard error display component. Used wherever an API error must be shown.
 */
export default function ErrorCard({ code, message }: ErrorCardProps) {
  return (
    <div
      role="alert"
      className="rounded-xl border p-4 flex flex-col gap-1"
      style={{
        borderColor: 'var(--color-danger)',
        backgroundColor: '#FFF1F0',
        borderRadius: 'var(--radius-md)',
      }}
    >
      {code && (
        <span
          className="text-xs font-mono font-semibold uppercase"
          style={{ color: 'var(--color-danger)' }}
        >
          {code}
        </span>
      )}
      <p className="text-sm" style={{ color: 'var(--color-foreground)' }}>
        {message}
      </p>
    </div>
  )
}
