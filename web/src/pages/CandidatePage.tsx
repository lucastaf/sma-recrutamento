import { useCallback } from 'react';
import { Link, useParams } from 'react-router-dom';
import { api } from '../api/client';
import { ErrorMessage } from '../components/ErrorMessage';
import { CandidateStatusBadge } from '../components/StatusBadge';
import { useLoad } from '../hooks/useLoad';
import { formatDateTime, formatScore } from '../lib/format';

export function CandidatePage() {
  const { openingId, candidateId } = useParams();
  const id = Number(candidateId);
  const loader = useCallback(() => api.getCandidate(id), [id]);
  const { data, error } = useLoad(loader);

  if (error) return <ErrorMessage message={error} />;
  if (!data) return <p className="muted">Carregando…</p>;

  return (
    <>
      <p className="breadcrumb">
        <Link to={`/vagas/${openingId}`}>← {data.openingTitle}</Link>
      </p>
      <div className="page-header">
        <h1>
          {data.name} <CandidateStatusBadge status={data.status} />
        </h1>
        <p>
          {data.email} · enviada em {formatDateTime(data.appliedAt)}
        </p>
      </div>

      <section className="card">
        <h2>Análise</h2>
        {data.analysis ? (
          <>
            <div className="scores">
              <Score label="Textual" value={data.analysis.textualScore} />
              <Score label="LLM" value={data.analysis.llmScore} />
              <Score label="Embeddings" value={data.analysis.embeddingScore} />
              <Score
                label="Final (média)"
                value={data.analysis.finalScore}
                strong
              />
            </div>
            {data.analysis.llmJustification && (
              <p className="small">
                <strong>Justificativa da LLM:</strong>{' '}
                {data.analysis.llmJustification}
              </p>
            )}
          </>
        ) : (
          <p className="muted">
            {data.status === 'CONCLUIDO'
              ? 'Esta candidatura foi concluída sem análise (currículo não pôde ser lido).'
              : 'Análise ainda não concluída. Recarregue a página para atualizar.'}
          </p>
        )}
      </section>

      <section className="card">
        <h2>Entrevista</h2>
        {data.schedule ? (
          <p>
            Marcada para{' '}
            <strong>{formatDateTime(data.schedule.scheduleTime)}</strong> (
            {data.schedule.done ? 'realizada' : 'não realizada'}) ·{' '}
            <Link to={`/agenda#entrevista-${data.schedule.id}`}>
              Ver na agenda
            </Link>
          </p>
        ) : (
          <p className="muted">Sem entrevista agendada.</p>
        )}
      </section>

      <section className="card">
        <div className="toolbar">
          <h2>Currículo</h2>
          <a
            className="btn btn-secondary"
            href={api.curriculumUrl(data.id)}
            target="_blank"
            rel="noreferrer"
          >
            Abrir PDF original
          </a>
        </div>
        {data.curriculumText ? (
          <pre className="resume-text">{data.curriculumText}</pre>
        ) : (
          <p className="muted">Texto ainda não extraído.</p>
        )}
      </section>
    </>
  );
}

function Score({
  label,
  value,
  strong,
}: {
  label: string;
  value: number;
  strong?: boolean;
}) {
  return (
    <div className={`score ${strong ? 'score-strong' : ''}`}>
      <span className="score-value">{formatScore(value)}</span>
      <span className="score-label">{label}</span>
    </div>
  );
}
