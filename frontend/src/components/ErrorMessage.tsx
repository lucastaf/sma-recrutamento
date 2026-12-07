export function ErrorMessage({ message }: { message: string | null | undefined }) {
  if (!message) return null
  return (
    <div className="alert alert-error" role="alert">
      {message}
    </div>
  )
}
