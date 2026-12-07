import { createFileRoute } from '@tanstack/react-router';
import { AgendaPage } from '@/features/interviews/agenda-page';

export const Route = createFileRoute('/agenda')({
  component: AgendaPage,
});
