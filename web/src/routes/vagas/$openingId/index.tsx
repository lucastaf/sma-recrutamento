import { createFileRoute } from '@tanstack/react-router';
import { NotFoundState } from '@/components/not-found-state';
import { OpeningDetailPage } from '@/features/openings/opening-detail-page';
import { parseId } from '@/lib/route-params';

export const Route = createFileRoute('/vagas/$openingId/')({
  component: OpeningRoute,
});

function OpeningRoute() {
  const { openingId } = Route.useParams();
  const id = parseId(openingId);
  if (id === null) return <NotFoundState title="Vaga não encontrada" />;
  return <OpeningDetailPage key={id} openingId={id} />;
}
