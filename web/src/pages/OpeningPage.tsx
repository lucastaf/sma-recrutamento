import { type FormEvent, useCallback, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { api, errorMessage } from '../api/client';
import { ErrorMessage } from '../components/ErrorMessage';
import {
  CandidateStatusBadge,
  OpeningStatusBadge,
} from '../components/StatusBadge';
import { useLoad } from '../hooks/useLoad';
import { formatDateTime, formatScore } from '../lib/format';

const MAX_PDF_BYTES = 2 * 1024 * 1024;

export function OpeningPage() {
  const openingId = Number(useParams().openingId);
  const navigate = useNavigate();
  const openingLoader = useCallback(
    () => api.getOpening(openingId),
    [openingId],
  );
  const candidatesLoader = useCallback(
    () => api.listCandidates(openingId),
    [openingId],
  );
  const opening = useLoad(openingLoader);
  const candidates = useLoad(candidatesLoader);
  const [actionError, setActionError] = useState<string | null>(null);

  async function run(action: () => Promise<unknown>) {
    setActionError(null);
    try {
      await action();
      await opening.reload();
    } catch (e) {
      setActionError(errorMessage(e));
    }
  }

  const data = opening.data;
  if (opening.error) return <ErrorMessage message={opening.error} />;
  if (!data) return <p className="muted">Carregando…</p>;

  return (
    <>
      <p className="breadcrumb">
        <Link to="/vagas">← Vagas</Link>
      </p>
      <div className="page-header">
        <h1>
          {data.title} <OpeningStatusBadge open={data.open} />
        </h1>
        <p>{data.description}</p>
      </div>

      <section className="card">
        <div className="toolbar">
          <h2>Configuração</h2>
          <div className="actions">
            <button
              type="button"
              className="btn btn-secondary"
              onClick={() =>
                void run(() => api.setOpeningOpen(openingId, !data.open))
              }
            >
              {data.open ? 'Fechar vaga' : 'Reabrir vaga'}
            </button>
            <button
              type="button"
              className="btn btn-danger"
              onClick={() => {
                if (!window.confirm('Excluir esta vaga e seus requisitos?'))
                  return;
                void run(async () => {
                  await api.deleteOpening(openingId);
                  navigate('/vagas');
                });
              }}
            >
              Excluir vaga
            </button>
          </div>
        </div>
        <ErrorMessage message={actionError} />
        <p className="small">
          Score mínimo para entrevista: <strong>{data.minScore}</strong> ·
          Máximo de entrevistas: <strong>{data.maxSchedules}</strong>
        </p>
        <table className="table">
          <thead>
            <tr>
              <th>Requisito</th>
              <th>Peso</th>
              <th />
            </tr>
          </thead>
          <tbody>
            {data.requisites.map((requisite) => (
              <tr key={requisite.id}>
                <td>{requisite.text}</td>
                <td>{requisite.weight}</td>
                <td className="actions-col">
                  <button
                    type="button"
                    className="btn btn-danger"
                    onClick={() =>
                      void run(() =>
                        api.deleteRequisite(openingId, requisite.id),
                      )
                    }
                  >
                    Remover
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        <NewRequisiteForm
          onAdd={(text, weight) =>
            run(() => api.addRequisite(openingId, { text, weight }))
          }
        />
      </section>

      <ApplyForm
        openingId={openingId}
        open={data.open}
        onApplied={candidates.reload}
      />

      <section className="card">
        <h2>Candidaturas</h2>
        <ErrorMessage message={candidates.error} />
        {candidates.data && candidates.data.length === 0 && (
          <p className="muted">Nenhuma candidatura enviada.</p>
        )}
        {candidates.data && candidates.data.length > 0 && (
          <table className="table">
            <thead>
              <tr>
                <th>Candidato</th>
                <th>Enviada em</th>
                <th>Status</th>
                <th>Score final</th>
                <th>Entrevista</th>
              </tr>
            </thead>
            <tbody>
              {candidates.data.map((candidate) => (
                <tr key={candidate.id}>
                  <td>
                    <Link
                      to={`/vagas/${openingId}/candidaturas/${candidate.id}`}
                    >
                      {candidate.name}
                    </Link>
                    <div className="muted small">{candidate.email}</div>
                  </td>
                  <td>{formatDateTime(candidate.appliedAt)}</td>
                  <td>
                    <CandidateStatusBadge status={candidate.status} />
                  </td>
                  <td>{formatScore(candidate.finalScore)}</td>
                  <td>
                    {candidate.scheduleId ? (
                      <Link to={`/agenda#entrevista-${candidate.scheduleId}`}>
                        Ver na agenda
                      </Link>
                    ) : (
                      '—'
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </section>
    </>
  );
}

function NewRequisiteForm({
  onAdd,
}: {
  onAdd: (text: string, weight: number) => Promise<void>;
}) {
  const [text, setText] = useState('');
  const [weight, setWeight] = useState(10);

  async function submit(event: FormEvent) {
    event.preventDefault();
    if (!text.trim()) return;
    await onAdd(text.trim(), weight);
    setText('');
  }

  return (
    <form className="requisite-row" onSubmit={(e) => void submit(e)}>
      <input
        aria-label="Novo requisito"
        placeholder="Novo requisito"
        value={text}
        onChange={(e) => setText(e.target.value)}
        maxLength={255}
      />
      <input
        aria-label="Peso do novo requisito"
        type="number"
        min={0}
        max={100}
        step={1}
        value={weight}
        onChange={(e) => setWeight(Number(e.target.value))}
      />
      <button type="submit" className="btn btn-secondary">
        Adicionar
      </button>
    </form>
  );
}

function ApplyForm({
  openingId,
  open,
  onApplied,
}: {
  openingId: number;
  open: boolean;
  onApplied: () => Promise<void>;
}) {
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [file, setFile] = useState<File | null>(null);
  const [sending, setSending] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = event.currentTarget;
    setError(null);
    setSuccess(null);
    if (!file) {
      setError('Selecione o currículo em PDF.');
      return;
    }
    if (file.size > MAX_PDF_BYTES) {
      setError('O PDF excede o limite de 2 MB.');
      return;
    }
    setSending(true);
    try {
      await api.applyToOpening(openingId, {
        name: name.trim(),
        email: email.trim(),
        file,
      });
      setSuccess(
        'Candidatura enviada. Os agentes processam o currículo automaticamente; recarregue a página para ver o resultado.',
      );
      setName('');
      setEmail('');
      setFile(null);
      form.reset();
      await onApplied();
    } catch (e) {
      setError(errorMessage(e));
    } finally {
      setSending(false);
    }
  }

  return (
    <section className="card">
      <h2>Enviar candidatura</h2>
      {!open && (
        <div className="alert alert-warning">
          A vaga está fechada e não aceita novos currículos.
        </div>
      )}
      <form className="form" onSubmit={(e) => void submit(e)}>
        <div className="form-row">
          <label>
            Nome
            <input
              value={name}
              onChange={(e) => setName(e.target.value)}
              required
              maxLength={255}
              disabled={!open}
            />
          </label>
          <label>
            E-mail
            <input
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
              maxLength={255}
              disabled={!open}
            />
          </label>
        </div>
        <label>
          Currículo (PDF de até 2 MB)
          <input
            type="file"
            accept="application/pdf,.pdf"
            onChange={(e) => setFile(e.target.files?.[0] ?? null)}
            required
            disabled={!open}
          />
        </label>
        <ErrorMessage message={error} />
        {success && <div className="alert alert-success">{success}</div>}
        <div>
          <button
            className="btn btn-primary"
            type="submit"
            disabled={!open || sending}
          >
            {sending ? 'Enviando…' : 'Enviar candidatura'}
          </button>
        </div>
      </form>
    </section>
  );
}
