import { Fragment, useMemo, useState } from 'react'
import { api } from '../api/client'
import { Badge } from '../components/Badge'
import { ErrorMessage } from '../components/ErrorMessage'
import { usePolling } from '../hooks/usePolling'
import { formatDateTime } from '../lib/format'
import { TIPO_MENSAGEM } from '../lib/labels'

export function ComunicacoesPage() {
  const [candidaturaId, setCandidaturaId] = useState<number | null>(null)
  const mensagens = usePolling(() => api.listarComunicacoes(candidaturaId), 5000, [candidaturaId])
  const candidaturas = usePolling(() => api.listarCandidaturas(), 0)
  const [aberta, setAberta] = useState<number | null>(null)
  const lista = mensagens.data ?? []

  const opcoes = useMemo(
    () =>
      (candidaturas.data ?? [])
        .map((c) => ({ id: c.id, nome: c.nome ?? c.arquivoNome }))
        .sort((a, b) => a.nome.localeCompare(b.nome)),
    [candidaturas.data],
  )

  return (
    <>
      <div className="page-header">
        <h1>Comunicações</h1>
        <p>E-mails enviados pelo agente de comunicação e respostas recebidas dos candidatos.</p>
      </div>

      <section className="card">
        <div className="toolbar">
          <label>
            Candidato
            <select
              value={candidaturaId ?? ''}
              onChange={(e) => setCandidaturaId(e.target.value ? Number(e.target.value) : null)}
            >
              <option value="">Todos</option>
              {opcoes.map((o) => (
                <option key={o.id} value={o.id}>
                  {o.nome}
                </option>
              ))}
            </select>
          </label>
          <span className="muted small">{lista.length} mensagem(ns)</span>
        </div>

        <ErrorMessage message={mensagens.error} />

        {lista.length === 0 && !mensagens.loading ? (
          <p className="muted">Nenhuma comunicação registrada.</p>
        ) : (
          <table className="table">
            <thead>
              <tr>
                <th>Data</th>
                <th>Candidato</th>
                <th>Direção</th>
                <th>Tipo</th>
                <th>Assunto</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {lista.map((m) => (
                <Fragment key={m.id}>
                  <tr className={`clickable ${aberta === m.id ? 'open' : ''}`} onClick={() => setAberta(aberta === m.id ? null : m.id)}>
                    <td className="nowrap">{formatDateTime(m.criadoEm)}</td>
                    <td className="strong">{m.candidato}</td>
                    <td>{m.direcao === 'ENVIADA' ? '↗ enviada' : '↙ recebida'}</td>
                    <td>{TIPO_MENSAGEM[m.tipo]}</td>
                    <td>{m.assunto}</td>
                    <td>
                      {m.status === 'ENVIADO' && <Badge tone="success">Enviado</Badge>}
                      {m.status === 'RECEBIDO' && <Badge tone="info">Recebido</Badge>}
                      {m.status === 'FALHOU' && (
                        <Badge tone="danger" title={m.erro ?? undefined}>
                          Falhou
                        </Badge>
                      )}
                    </td>
                  </tr>
                  {aberta === m.id && (
                    <tr className="details-row">
                      <td colSpan={6}>
                        <div className="details">
                          {m.para && (
                            <p className="small">
                              <strong>Para:</strong> {m.para}
                            </p>
                          )}
                          {m.erro && <ErrorMessage message={`Falha: ${m.erro}`} />}
                          <pre className="message-body">{m.corpo}</pre>
                        </div>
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
