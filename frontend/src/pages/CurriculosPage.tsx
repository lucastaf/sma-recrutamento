import { Fragment, useState } from 'react'
import { api } from '../api/client'
import type { Candidatura } from '../api/types'
import { ActionButton } from '../components/ActionButton'
import { AnalysisDetails } from '../components/AnalysisDetails'
import { ErrorMessage } from '../components/ErrorMessage'
import { ScoreBadge } from '../components/ScoreBadge'
import { StatusBadge } from '../components/StatusBadge'
import { usePolling } from '../hooks/usePolling'
import { formatDateTime } from '../lib/format'

export function CurriculosPage() {
  const [vagaId, setVagaId] = useState<number | null>(null)
  const vagas = usePolling(api.listarVagas, 0)
  const candidaturas = usePolling(() => api.listarCandidaturas(vagaId), 5000, [vagaId])
  const [aberta, setAberta] = useState<number | null>(null)
  const [erroAcao, setErroAcao] = useState<string | null>(null)
  const lista = candidaturas.data ?? []

  async function executar(acao: () => Promise<void>) {
    setErroAcao(null)
    await acao()
    // A ação é processada pelos agentes de forma assíncrona; recarrega logo e de novo pelo polling.
    window.setTimeout(() => void candidaturas.reload(), 600)
  }

  return (
    <>
      <div className="page-header">
        <h1>Currículos e análises</h1>
        <p>
          A análise é apoio à decisão: quem decide quem segue para a entrevista é o RH. A página é atualizada a cada
          5 segundos.
        </p>
      </div>

      <section className="card">
        <div className="toolbar">
          <label>
            Vaga
            <select value={vagaId ?? ''} onChange={(e) => setVagaId(e.target.value ? Number(e.target.value) : null)}>
              <option value="">Todas</option>
              {(vagas.data ?? []).map((v) => (
                <option key={v.id} value={v.id}>
                  {v.titulo}
                </option>
              ))}
            </select>
          </label>
          <span className="muted small">{lista.length} candidatura(s)</span>
        </div>

        <ErrorMessage message={candidaturas.error ?? erroAcao} />

        {lista.length === 0 && !candidaturas.loading ? (
          <p className="muted">Nenhum currículo enviado ainda.</p>
        ) : (
          <table className="table">
            <thead>
              <tr>
                <th>Candidato</th>
                <th>Vaga</th>
                <th>Nota</th>
                <th>Status</th>
                <th className="actions-col">Ações</th>
              </tr>
            </thead>
            <tbody>
              {lista.map((c) => (
                <Fragment key={c.id}>
                  <tr className={`clickable ${aberta === c.id ? 'open' : ''}`} onClick={() => setAberta(aberta === c.id ? null : c.id)}>
                    <td>
                      <div className="strong">{c.nome ?? c.arquivoNome}</div>
                      <div className="muted small">{c.email ?? 'e-mail não identificado'}</div>
                    </td>
                    <td>{c.vagaTitulo}</td>
                    <td>{c.analise ? <ScoreBadge analise={c.analise} /> : <span className="muted">—</span>}</td>
                    <td>
                      <StatusBadge status={c.status} />
                    </td>
                    <td className="actions-col" onClick={(e) => e.stopPropagation()}>
                      <Acoes candidatura={c} executar={executar} onError={setErroAcao} />
                    </td>
                  </tr>
                  {aberta === c.id && (
                    <tr className="details-row">
                      <td colSpan={5}>
                        <Detalhes candidatura={c} />
                      </td>
                    </tr>
                  )}
                </Fragment>
              ))}
            </tbody>
          </table>
        )}
      </section>
    </>
  )
}

function Acoes({
  candidatura: c,
  executar,
  onError,
}: {
  candidatura: Candidatura
  executar: (acao: () => Promise<void>) => Promise<void>
  onError: (message: string) => void
}) {
  const nome = c.nome ?? c.arquivoNome
  switch (c.status) {
    case 'ANALISADO':
    case 'SELECIONADO':
      return (
        <div className="actions">
          <ActionButton
            label={c.status === 'ANALISADO' ? 'Selecionar para entrevista' : 'Agendar entrevista'}
            variant="primary"
            onError={onError}
            onAction={() => executar(() => api.selecionar(c.id))}
          />
          <ActionButton
            label="Rejeitar"
            variant="danger"
            confirm={`Rejeitar ${nome}? O candidato será avisado por e-mail.`}
            onError={onError}
            onAction={() => executar(() => api.rejeitar(c.id))}
          />
        </div>
      )
    case 'AGUARDANDO_CANDIDATO':
      return (
        <ActionButton
          label="Gerar nova proposta"
          confirm={`Enviar novos horários para ${nome}? A proposta atual será cancelada.`}
          onError={onError}
          onAction={() => executar(() => api.novaProposta(c.id))}
        />
      )
    default:
      return <span className="muted small">—</span>
  }
}

function Detalhes({ candidatura: c }: { candidatura: Candidatura }) {
  return (
    <div className="details">
      <div className="details-meta">
        <span>
          <strong>Arquivo:</strong>{' '}
          <a href={api.arquivoUrl(c.id)} target="_blank" rel="noreferrer">
            {c.arquivoNome}
          </a>
        </span>
        <span>
          <strong>E-mail:</strong> {c.email ?? '—'}
        </span>
        <span>
          <strong>Telefone:</strong> {c.telefone ?? '—'}
        </span>
        <span>
          <strong>Enviado em:</strong> {formatDateTime(c.criadoEm)}
        </span>
      </div>
      {c.analise ? (
        <AnalysisDetails analise={c.analise} />
      ) : (
        <p className="muted">
          {c.status === 'ERRO_ANALISE' ? 'Não foi possível analisar este currículo.' : 'Análise em andamento…'}
        </p>
      )}
    </div>
  )
}
