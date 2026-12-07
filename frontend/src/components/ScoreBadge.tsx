import type { Analise } from '../api/types'
import { RECOMENDACAO } from '../lib/labels'

/** Nota da análise, sempre indicando quem a produziu (Claude ou palavras-chave). */
export function ScoreBadge({ analise }: { analise: Analise }) {
  const { tone } = RECOMENDACAO[analise.recomendacao]
  const aproximada = analise.analisador !== 'claude'
  return (
    <span className="score">
      <span className={`score-value tone-${tone}`}>{analise.nota}</span>
      <span className={`score-source ${aproximada ? 'is-approx' : ''}`}>
        {aproximada ? 'palavras-chave (aproximada)' : 'Claude'}
      </span>
    </span>
  )
}
