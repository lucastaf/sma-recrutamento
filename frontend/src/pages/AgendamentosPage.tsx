import { useState } from 'react'
import { api } from '../api/client'
import type { Proposta } from '../api/types'
import { ActionButton } from '../components/ActionButton'
import { Badge } from '../components/Badge'
import { ErrorMessage } from '../components/ErrorMessage'
import { PropostaBadge } from '../components/StatusBadge'
import { usePolling } from '../hooks/usePolling'
import { formatDateTime, formatSlot } from '../lib/format'

export function AgendamentosPage() {
  const agendamentos = usePolling(api.listarAgendamentos, 5000)
  const [somentePendentes, setSomentePendentes] = useState(true)
  const [erroAcao, setErroAcao] = useState<string | null>(null)
  const entrevistas = agendamentos.data?.entrevistas ?? []
  const propostas = (agendamentos.data?.propostas ?? []).filter(
    (p) => !somentePendentes || p.status === 'PENDENTE' || p.status === 'RESPONDIDA',
  )

  async function executar(acao: () => Promise<void>) {
    setErroAcao(null)
    await acao()
    window.setTimeout(() => void agendamentos.reload(), 600)
  }

  return (
    <>
      <div className="page-header">
        <h1>Agendamentos</h1>
        <p>Entrevistas marcadas e horários propostos pelo agente de agendamento.</p>
      </div>

      <ErrorMessage message={agendamentos.error ?? erroAcao} />

      <section className="card">
        <h2>Entrevistas</h2>
        {entrevistas.length === 0 ? (
          <p className="muted">Nenhuma entrevista agendada.</p>
        ) : (
          <table className="table">
            <thead>
              <tr>
                <th>Candidato</th>
                <th>Vaga</th>
                <th>Entrevistador</th>
                <th>Data e horário</th>
                <th>Status</th>
                <th className="actions-col">Ações</th>
              </tr>
            </thead>
            <tbody>
              {entrevistas.map((e) => (
                <tr key={e.id} className={e.status === 'CANCELADA' ? 'dimmed' : ''}>
                  <td className="strong">{e.candidato}</td>
                  <td>{e.vagaTitulo}</td>
                  <td>{e.entrevistador}</td>
                  <td>{formatSlot(e.inicio, e.fim)}</td>
                  <td>
                    {e.status === 'CONFIRMADA' ? (
                      <Badge tone="success">Confirmada{e.lembreteEnviado ? ' · lembrete enviado' : ''}</Badge>
                    ) : (
                      <Badge tone="muted">Cancelada</Badge>
                    )}
                  </td>
                  <td className="actions-col">
                    {e.status === 'CONFIRMADA' && (
                      <div className="actions">
                        <ActionButton
                          label="Reagendar"
                          confirm={`Reagendar a entrevista de ${e.candidato}? Novos horários serão enviados ao candidato.`}
                          onError={setErroAcao}
                          onAction={() => executar(() => api.reagendar(e.id))}
                        />
                        <ActionButton
                          label="Cancelar"
                          variant="danger"
                          confirm={`Cancelar a entrevista de ${e.candidato}?`}
                          onError={setErroAcao}
                          onAction={() => executar(() => api.cancelar(e.id))}
                        />
                      </div>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </section>

      <section className="card">
        <div className="toolbar">
          <h2>Propostas de horário</h2>
          <label className="checkbox">
            <input type="checkbox" checked={somentePendentes} onChange={(e) => setSomentePendentes(e.target.checked)} />
            Mostrar só as em aberto
          </label>
        </div>
        {propostas.length === 0 ? (
          <p className="muted">Nenhuma proposta {somentePendentes ? 'em aberto' : ''}.</p>
        ) : (
          <div className="proposals">
            {propostas.map((p) => (
              <PropostaCard key={p.id} proposta={p} />
            ))}
          </div>
        )}
      </section>
    </>
  )
}

function PropostaCard({ proposta: p }: { proposta: Proposta }) {
  return (
    <article className="proposal">
      <header>
        <div>
          <div className="strong">{p.candidato}</div>
          <div className="muted small">{p.vagaTitulo}</div>
        </div>
        <PropostaBadge status={p.status} />
      </header>
      <ul className="slots">
        {p.horarios.map((h) => (
          <li
            key={h.id}
            className={h.id === p.horarioEscolhidoId ? 'chosen' : h.recusado ? 'refused' : ''}
            title={h.recusado ? 'Recusado ou indisponível' : undefined}
          >
            {formatSlot(h.inicio, h.fim)} · {h.entrevistador}
            {h.id === p.horarioEscolhidoId && <strong> ← escolhido</strong>}
          </li>
        ))}
      </ul>
      <footer className="muted small">
        Criada em {formatDateTime(p.criadoEm)}
        {p.status === 'PENDENTE' && <> · link válido até {formatDateTime(p.expiraEm)}</>}
        {p.respondidaEm && <> · respondida em {formatDateTime(p.respondidaEm)}</>}
      </footer>
    </article>
  )
}
