import { useState } from 'react'
import { errorMessage } from '../api/client'

interface Props {
  label: string
  onAction: () => Promise<void>
  confirm?: string
  variant?: 'primary' | 'secondary' | 'danger'
  onError?: (message: string) => void
}

/** Botão para ações assíncronas: confirma (opcional), desabilita enquanto executa e reporta erros. */
export function ActionButton({ label, onAction, confirm, variant = 'secondary', onError }: Props) {
  const [busy, setBusy] = useState(false)

  async function handleClick() {
    if (confirm && !window.confirm(confirm)) return
    setBusy(true)
    try {
      await onAction()
    } catch (e) {
      const message = errorMessage(e)
      if (onError) onError(message)
      else window.alert(message)
    } finally {
      setBusy(false)
    }
  }

  return (
    <button type="button" className={`btn btn-${variant}`} disabled={busy} onClick={() => void handleClick()}>
      {busy ? '…' : label}
    </button>
  )
}
