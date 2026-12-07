import { createFileRoute } from '@tanstack/react-router';
import { NotFoundState } from '@/components/not-found-state';
import { CandidateDetailPage } from '@/features/candidates/candidate-detail-page';
import { parseId } from '@/lib/route-params';

export const Route = createFileRoute(
  '/vagas/$openingId/candidatos/$candidateId',
)({
  component: CandidateRoute,
});

function CandidateRoute() {
  const params = Route.useParams();
  const openingId = parseId(params.openingId);
  const candidateId = parseId(params.candidateId);
  if (openingId === null || candidateId === null)
    return <NotFoundState title="Candidatura não encontrada" />;
  return (
    <CandidateDetailPage
      key={candidateId}
      openingId={openingId}
      candidateId={candidateId}
    />
  );
}
