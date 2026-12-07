import { useCallback, useState } from 'react';
import { Link } from 'react-router-dom';
import { api, errorMessage } from '../api/client';
import { ErrorMessage } from '../components/ErrorMessage';
import { useLoad } from '../hooks/useLoad';
import { formatDateTime } from '../lib/format';

export function SchedulePage() {
  const loader = useCallback(() => api.listSchedules(), []);
  const { data, error, loading, reload } = useLoad(loader);
  const [actionError, setActionError] = useState<string | null>(null);

  async function toggle(id: number, done: boolean) {
    setActionError(null);
    try {
      await api.setScheduleDone(id, done);
      await reload();
    } catch (e) {
      setActionError(errorMessage(e));
    }
  }

  return (
    <>
      <div className="page-header">
        <h1>Agenda</h1>
        <p>
          Entrevistas marcadas pelo agente de agendamento (segunda a sexta,
          horário de Brasília). Marcar como realizada não libera a vaga: toda
          entrevista conta para o limite.
        </p>
      </div>
      <section className="card">
        <ErrorMessage message={error ?? actionError} />
        {loading && <p className="muted">Carregando…</p>}
        {data && data.length === 0 && (
          <p className="muted">Nenhuma entrevista agendada.</p>
        )}
        {data && data.length > 0 && (
          <table className="table">
            <thead>
              <tr>
                <th>Data e horário</th>
                <th>Candidato</th>
                <th>Vaga</th>
                <th>Realizada</th>
              </tr>
            </thead>
            <tbody>
              {data.map((item) => (
                <tr key={item.id} id={`entrevista-${item.id}`}>
                  <td>{formatDateTime(item.scheduleTime)}</td>
                  <td>
                    <Link
                      to={`/vagas/${item.openingId}/candidaturas/${item.candidateId}`}
                    >
                      {item.candidateName}
                    </Link>
                  </td>
                  <td>
                    <Link to={`/vagas/${item.openingId}`}>
                      {item.openingTitle}
                    </Link>
                  </td>
                  <td>
                    <label className="checkbox">
                      <input
                        type="checkbox"
                        checked={item.done}
                        onChange={(e) => void toggle(item.id, e.target.checked)}
                      />
                      {item.done ? 'Realizada' : 'Não realizada'}
                    </label>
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
