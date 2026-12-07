import type { CandidateStatus } from '../api/types';

export function CandidateStatusBadge({ status }: { status: CandidateStatus }) {
  return status === 'CONCLUIDO' ? (
    <span className="badge badge-success">Concluído</span>
  ) : (
    <span className="badge badge-info">Em andamento</span>
  );
}

export function OpeningStatusBadge({ open }: { open: boolean }) {
  return open ? (
    <span className="badge badge-success">Aberta</span>
  ) : (
    <span className="badge badge-muted">Fechada</span>
  );
}
