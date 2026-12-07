import { createFileRoute } from '@tanstack/react-router';
import { OpeningsPage } from '@/features/openings/openings-page';

export const Route = createFileRoute('/vagas/')({
  component: OpeningsPage,
});
