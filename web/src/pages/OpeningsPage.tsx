import { type FormEvent, useCallback, useState } from 'react';
import { Link } from 'react-router-dom';
import { api, errorMessage } from '../api/client';
import type { RequisiteInput } from '../api/types';
import { ErrorMessage } from '../components/ErrorMessage';
import { OpeningStatusBadge } from '../components/StatusBadge';
import { useLoad } from '../hooks/useLoad';
import { formatDateTime } from '../lib/format';

interface RequisiteRow extends RequisiteInput {
  key: number;
}

let nextKey = 1;
const newRow = (): RequisiteRow => ({ key: nextKey++, text: '', weight: 10 });

export function OpeningsPage() {
  const loader = useCallback(() => api.listOpenings(), []);
  const { data: openings, error, loading, reload } = useLoad(loader);

  return (
    <>
      <div className="page-header">
        <h1>Vagas</h1>
        <p>
          O processamento das candidaturas é automático. Recarregue a página
          para ver o andamento.
        </p>
      </div>

      <section className="card">
        <h2>Vagas cadastradas</h2>
        <ErrorMessage message={error} />
        {loading && <p className="muted">Carregando…</p>}
        {openings && openings.length === 0 && (
          <p className="muted">Nenhuma vaga cadastrada.</p>
        )}
        {openings && openings.length > 0 && (
          <table className="table">
            <thead>
              <tr>
                <th>Título</th>
                <th>Status</th>
                <th>Criada em</th>
              </tr>
            </thead>
            <tbody>
              {openings.map((opening) => (
                <tr key={opening.id}>
                  <td>
                    <Link to={`/vagas/${opening.id}`}>{opening.title}</Link>
                  </td>
                  <td>
                    <OpeningStatusBadge open={opening.open} />
                  </td>
                  <td>{formatDateTime(opening.createdAt)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </section>

      <NewOpeningForm onCreated={reload} />
    </>
  );
}

function NewOpeningForm({ onCreated }: { onCreated: () => Promise<void> }) {
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [minScore, setMinScore] = useState(70);
  const [maxSchedules, setMaxSchedules] = useState(5);
  const [open, setOpen] = useState(true);
  const [rows, setRows] = useState<RequisiteRow[]>(() => [newRow()]);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  const weightSum = rows.reduce((sum, row) => sum + (row.weight || 0), 0);

  function updateRow(key: number, patch: Partial<RequisiteInput>) {
    setRows((current) =>
      current.map((row) => (row.key === key ? { ...row, ...patch } : row)),
    );
  }

  async function submit(event: FormEvent) {
    event.preventDefault();
    setError(null);
    setSuccess(null);
    const requisites = rows
      .filter((row) => row.text.trim() !== '')
      .map((row) => ({ text: row.text.trim(), weight: row.weight }));
    if (requisites.length === 0) {
      setError('Informe ao menos um requisito.');
      return;
    }
    if (
      requisites.some(
        (r) => !Number.isInteger(r.weight) || r.weight < 0 || r.weight > 100,
      )
    ) {
      setError('Cada peso deve ser um inteiro de 0 a 100.');
      return;
    }
    if (requisites.reduce((sum, r) => sum + r.weight, 0) <= 0) {
      setError('A soma dos pesos deve ser maior que zero.');
      return;
    }
    setSaving(true);
    try {
      await api.createOpening({
        title: title.trim(),
        description: description.trim(),
        minScore,
        maxSchedules,
        open,
        requisites,
      });
      setTitle('');
      setDescription('');
      setRows([newRow()]);
      setSuccess('Vaga cadastrada.');
      await onCreated();
    } catch (e) {
      setError(errorMessage(e));
    } finally {
      setSaving(false);
    }
  }

  return (
    <section className="card">
      <h2>Nova vaga</h2>
      <form className="form" onSubmit={(e) => void submit(e)}>
        <label>
          Título
          <input
            value={title}
            onChange={(e) => setTitle(e.target.value)}
            required
            maxLength={255}
          />
        </label>
        <label>
          Descrição
          <textarea
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            rows={3}
            required
          />
        </label>
        <div className="form-row">
          <label>
            Score mínimo para entrevista (0–100)
            <input
              type="number"
              min={0}
              max={100}
              value={minScore}
              onChange={(e) => setMinScore(Number(e.target.value))}
              required
            />
          </label>
          <label>
            Máximo de entrevistas
            <input
              type="number"
              min={1}
              value={maxSchedules}
              onChange={(e) => setMaxSchedules(Number(e.target.value))}
              required
            />
          </label>
          <label className="checkbox">
            <input
              type="checkbox"
              checked={open}
              onChange={(e) => setOpen(e.target.checked)}
            />
            Vaga aberta
          </label>
        </div>

        <fieldset className="requisites">
          <legend>Requisitos e pesos (inteiros de 0 a 100)</legend>
          {rows.map((row) => (
            <div className="requisite-row" key={row.key}>
              <input
                aria-label="Requisito"
                placeholder="Ex.: Java"
                value={row.text}
                onChange={(e) => updateRow(row.key, { text: e.target.value })}
                maxLength={255}
              />
              <input
                aria-label="Peso"
                type="number"
                min={0}
                max={100}
                step={1}
                value={row.weight}
                onChange={(e) =>
                  updateRow(row.key, { weight: Number(e.target.value) })
                }
              />
              <button
                type="button"
                className="btn btn-danger"
                disabled={rows.length === 1}
                onClick={() =>
                  setRows((current) => current.filter((r) => r.key !== row.key))
                }
              >
                Remover
              </button>
            </div>
          ))}
          <div className="requisite-footer">
            <button
              type="button"
              className="btn btn-secondary"
              onClick={() => setRows((current) => [...current, newRow()])}
            >
              Adicionar requisito
            </button>
            <span className="muted small">Soma dos pesos: {weightSum}</span>
          </div>
        </fieldset>

        <ErrorMessage message={error} />
        {success && <div className="alert alert-success">{success}</div>}
        <div>
          <button className="btn btn-primary" type="submit" disabled={saving}>
            {saving ? 'Salvando…' : 'Cadastrar vaga'}
          </button>
        </div>
      </form>
    </section>
  );
}
