import { useEffect, useState, type FormEvent } from 'react'
import { useSearchParams } from 'react-router-dom'
import { ApiError, api, errorMessage } from '../api/client'
import type { RespostaInfo } from '../api/types'
import { ErrorMessage } from '../components/ErrorMessage'
import { formatDateTime, formatSlot } from '../lib/format'

type Estado =
  | { tipo: 'carregando' }
  | { tipo: 'invalido'; mensagem: string }
  | { tipo: 'formulario'; info: RespostaInfo }
  | { tipo: 'enviado'; nenhum: boolean }

const NENHUM = 'nenhum'

/** Página pública do candidato, aberta pelo link do e-mail de convite. */
export function ResponderPage() {
  const [params] = useSearchParams()
  const token = params.get('token') ?? ''
  const [estado, setEstado] = useState<Estado>({ tipo: 'carregando' })
  const [escolha, setEscolha] = useState<string>('')
  const [enviando, setEnviando] = useState(false)
  const [erro, setErro] = useState<string | null>(null)

  useEffect(() => {
    if (!token) {
      setEstado({ tipo: 'invalido', mensagem: 'Link inválido.' })
      return
    }
    api
      .consultarResposta(token)
      .then((info) => setEstado({ tipo: 'formulario', info }))
      .catch((e: unknown) => setEstado({ tipo: 'invalido', mensagem: mensagemDeErro(e) }))
  }, [token])

  async function enviar(event: FormEvent) {
    event.preventDefault()
    if (!escolha) return
    setEnviando(true)
    setErro(null)
    try {
      await api.responder(token, escolha === NENHUM ? null : Number(escolha))
      setEstado({ tipo: 'enviado', nenhum: escolha === NENHUM })
    } catch (e) {
      if (e instanceof ApiError && (e.status === 404 || e.status === 410)) {
        setEstado({ tipo: 'invalido', mensagem: mensagemDeErro(e) })
      } else {
        setErro(errorMessage(e))
      }
    } finally {
      setEnviando(false)
    }
  }

  return (
    <div className="public-page">
      <section className="card public-card">
        <div className="brand brand-dark">
          <img src="/favicon.svg" alt="" width={28} height={28} />
          <strong>Recrutamento e Seleção</strong>
        </div>

        {estado.tipo === 'carregando' && <p className="muted">Carregando…</p>}

        {estado.tipo === 'invalido' && (
          <>
            <h1>Não foi possível abrir o convite</h1>
            <p>{estado.mensagem}</p>
            <p className="muted small">Se precisar de ajuda, responda ao e-mail que você recebeu.</p>
          </>
        )}

        {estado.tipo === 'enviado' && (
          <>
            <h1>Resposta enviada!</h1>
            <p>
              {estado.nenhum
                ? 'Obrigado por avisar. Vamos enviar novos horários para o seu e-mail.'
                : 'Obrigado! Você receberá a confirmação da entrevista por e-mail em instantes.'}
            </p>
          </>
        )}

        {estado.tipo === 'formulario' && (
          <form onSubmit={(e) => void enviar(e)} className="form">
            <h1>Escolha o horário da sua entrevista</h1>
            <p>
              {estado.info.candidato ? `Olá, ${estado.info.candidato}! ` : 'Olá! '}
              Vaga: <strong>{estado.info.vagaTitulo}</strong>
            </p>
            <fieldset className="slot-options">
              <legend>Horários disponíveis</legend>
              {estado.info.horarios.map((h) => (
                <label key={h.id} className={`slot-option ${escolha === String(h.id) ? 'selected' : ''}`}>
                  <input
                    type="radio"
                    name="horario"
                    value={h.id}
                    checked={escolha === String(h.id)}
                    onChange={(e) => setEscolha(e.target.value)}
                  />
                  <span>
                    <strong>{formatSlot(h.inicio, h.fim)}</strong>
                    <span className="muted small"> com {h.entrevistador}</span>
                  </span>
                </label>
              ))}
              <label className={`slot-option ${escolha === NENHUM ? 'selected' : ''}`}>
                <input
                  type="radio"
                  name="horario"
                  value={NENHUM}
                  checked={escolha === NENHUM}
                  onChange={(e) => setEscolha(e.target.value)}
                />
                <span>Nenhum destes horários serve para mim</span>
              </label>
            </fieldset>
            <ErrorMessage message={erro} />
            <button className="btn btn-primary" type="submit" disabled={!escolha || enviando}>
              {enviando ? 'Enviando…' : 'Enviar resposta'}
            </button>
            <p className="muted small">
              Este link pode ser usado uma única vez e vale até {formatDateTime(estado.info.expiraEm)}.
            </p>
          </form>
        )}
      </section>
    </div>
  )
}

function mensagemDeErro(e: unknown): string {
  if (e instanceof ApiError && e.status === 404) return 'Este link é inválido.'
  if (e instanceof ApiError && e.status === 410) return 'Este link já foi utilizado ou expirou.'
  return errorMessage(e)
}
