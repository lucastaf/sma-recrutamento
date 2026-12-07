import { CheckIcon } from 'lucide-react';
import { ScoreBar } from '@/components/score-bar';
import { ToneBadge } from '@/components/tone-badge';
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from '@/components/ui/card';
import { Separator } from '@/components/ui/separator';
import type { Analysis, CandidateOutcome } from '@/lib/api-types';
import { clampScore, formatDateTime, formatScore } from '@/lib/format';

const MODELS = [
  {
    key: 'textScore',
    label: 'Textual',
    hint: 'Requisitos encontrados no texto, ponderados pelo peso',
  },
  {
    key: 'llmScore',
    label: 'LLM',
    hint: 'Nota do modelo de linguagem comparando currículo e vaga',
  },
  {
    key: 'embeddingScore',
    label: 'Embeddings',
    hint: 'Similaridade de cosseno entre currículo e vaga',
  },
] as const;

/** Final score with the minimum line, then the three models that average into it. */
export function ScoresCard({
  analysis,
  outcome,
  fallbackMinScore,
}: {
  analysis: Analysis | null | undefined;
  outcome: CandidateOutcome;
  fallbackMinScore: number;
}) {
  if (!analysis) {
    return (
      <Card className="rounded-2xl">
        <CardHeader>
          <CardTitle className="font-heading text-base">
            Scores da análise
          </CardTitle>
          <CardDescription>{noAnalysisReason(outcome)}</CardDescription>
        </CardHeader>
      </Card>
    );
  }

  const minScore = analysis.minScore ?? fallbackMinScore;
  const passed = analysis.finalScore > minScore;

  return (
    <Card className="rounded-2xl">
      <CardHeader>
        <CardTitle className="font-heading text-base">
          Scores da análise
        </CardTitle>
        <CardDescription>
          Analisado em {formatDateTime(analysis.analyzedAt)}
        </CardDescription>
      </CardHeader>
      <CardContent className="flex flex-col gap-6">
        <div className="flex flex-col gap-4">
          <div className="flex flex-wrap items-end justify-between gap-3">
            <div className="flex flex-col">
              <span className="text-sm text-muted-foreground">Score final</span>
              <span className="font-heading text-5xl font-semibold tracking-tight tabular-nums">
                {formatScore(analysis.finalScore)}
              </span>
            </div>
            <ToneBadge
              tone={passed ? 'success' : 'warning'}
              className="h-6 px-2.5 text-sm"
            >
              {passed ? 'Acima do mínimo' : 'Igual ou abaixo do mínimo'}
            </ToneBadge>
          </div>
          <div className="flex flex-col gap-1.5">
            <ScoreBar
              value={analysis.finalScore}
              label="Score final"
              size="lg"
              tone={passed ? 'success' : 'warning'}
              threshold={minScore}
            />
            <div className="relative h-4 text-xs text-muted-foreground tabular-nums">
              <span className="absolute left-0">0</span>
              <span
                className="absolute -translate-x-1/2 font-medium whitespace-nowrap text-foreground"
                style={{
                  left: `${Math.min(90, Math.max(10, clampScore(minScore)))}%`,
                }}
              >
                mínimo {minScore}
              </span>
              <span className="absolute right-0">100</span>
            </div>
          </div>
          <p className="text-sm text-pretty text-muted-foreground">
            {passed
              ? `Passou do mínimo de ${minScore}, então o agente de agendamento foi acionado.`
              : `Para ir à entrevista, o score final precisa ser maior que ${minScore}.`}{' '}
            O final é a média dos três modelos abaixo.
          </p>
        </div>

        <Separator />

        <ul className="flex flex-col gap-5">
          {MODELS.map((model) => (
            <li key={model.key} className="flex flex-col gap-2">
              <div className="flex items-baseline justify-between gap-4">
                <div className="flex min-w-0 flex-col">
                  <span className="text-sm font-medium">{model.label}</span>
                  <span className="text-xs text-muted-foreground">
                    {model.hint}
                  </span>
                </div>
                <span className="font-heading text-lg font-semibold tabular-nums">
                  {formatScore(analysis[model.key])}
                </span>
              </div>
              <ScoreBar
                value={analysis[model.key]}
                label={`Score ${model.label}`}
              />
            </li>
          ))}
        </ul>
      </CardContent>
    </Card>
  );
}

function noAnalysisReason(outcome: CandidateOutcome): string {
  switch (outcome) {
    case 'PROCESSING':
      return 'A Nota ainda não terminou a análise. Os scores aparecem aqui assim que ficarem prontos.';
    case 'EXTRACTION_FAILED':
      return 'Sem análise: o texto do PDF não pôde ser extraído.';
    case 'ANALYSIS_FAILED':
      return 'Sem scores: os modelos de análise falharam.';
    default:
      return 'Nenhuma análise registrada para esta candidatura.';
  }
}

/** Requisites the textual search found and the LLM's short rationale. */
export function AnalysisDetails({ analysis }: { analysis: Analysis }) {
  return (
    <Card className="rounded-2xl">
      <CardContent className="flex flex-col gap-6">
        <section
          aria-labelledby="matched-title"
          className="flex flex-col gap-3"
        >
          <h2
            id="matched-title"
            className="font-heading text-base font-semibold"
          >
            Requisitos encontrados
          </h2>
          {analysis.matchedRequisites.length > 0 ? (
            <ul className="flex flex-wrap gap-2">
              {analysis.matchedRequisites.map((requisite) => (
                <li key={requisite}>
                  <ToneBadge tone="teal" className="h-6 px-2.5 text-sm">
                    <CheckIcon data-icon="inline-start" />
                    {requisite}
                  </ToneBadge>
                </li>
              ))}
            </ul>
          ) : (
            <p className="text-sm text-muted-foreground">
              Nenhum requisito apareceu no texto do currículo.
            </p>
          )}
        </section>
        <section
          aria-labelledby="rationale-title"
          className="flex flex-col gap-2"
        >
          <h2
            id="rationale-title"
            className="font-heading text-base font-semibold"
          >
            Justificativa do LLM
          </h2>
          {analysis.llmRationale ? (
            <p className="border-l-2 border-primary/40 pl-4 text-pretty whitespace-pre-line">
              {analysis.llmRationale}
            </p>
          ) : (
            <p className="text-sm text-muted-foreground">
              O modelo não enviou justificativa.
            </p>
          )}
        </section>
      </CardContent>
    </Card>
  );
}
