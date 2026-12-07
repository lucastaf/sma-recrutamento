import type { Analise } from '../api/types'
import { formatDateTime } from '../lib/format'
import { RECOMENDACAO } from '../lib/labels'
import { Badge } from './Badge'

function List({ title, items, kind }: { title: string; items: string[]; kind: 'ok' | 'missing' | 'plain' }) {
  return (
    <div className="analysis-list">
      <h4>{title}</h4>
      {items.length === 0 ? (
        <p className="muted">—</p>
      ) : (
        <ul className={`list-${kind}`}>
          {items.map((item, i) => (
            <li key={i}>{item}</li>
          ))}
        </ul>
      )}
    </div>
  )
}

export function AnalysisDetails({ analise }: { analise: Analise }) {
  const rec = RECOMENDACAO[analise.recomendacao]
  return (
    <div className="analysis">
      <div className="analysis-header">
        <Badge tone={rec.tone}>Recomendação {rec.label.toLowerCase()}</Badge>
        <span className="muted small">
          {analise.analisador === 'claude'
            ? `Analisado por ${analise.modelo ?? 'Claude'}`
            : 'Análise aproximada por palavras-chave'}{' '}
          em {formatDateTime(analise.criadoEm)}
        </span>
      </div>
      <p className="analysis-summary">{analise.resumo}</p>
      <div className="analysis-grid">
        <List title="Requisitos atendidos" items={analise.requisitosAtendidos} kind="ok" />
        <List title="Requisitos não evidenciados" items={analise.requisitosFaltantes} kind="missing" />
        <List title="Pontos fortes" items={analise.pontosFortes} kind="plain" />
        <List title="Pontos de atenção" items={analise.pontosAtencao} kind="plain" />
      </div>
    </div>
  )
}
