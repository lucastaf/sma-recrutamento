import { useLocation } from '@tanstack/react-router';
import { CalendarXIcon } from 'lucide-react';
import { useEffect, useMemo, useState } from 'react';
import { PageHeader } from '@/components/page-header';
import { QueryError } from '@/components/query-error';
import { Segmented } from '@/components/segmented';
import {
  Empty,
  EmptyDescription,
  EmptyHeader,
  EmptyMedia,
  EmptyTitle,
} from '@/components/ui/empty';
import { Skeleton } from '@/components/ui/skeleton';
import type { Interview } from '@/lib/api-types';
import { dayKey, formatDayHeader, plural } from '@/lib/format';
import { usePageTitle } from '@/lib/use-page-title';
import { InterviewItem } from './interview-item';
import { useInterviews } from './queries';

type Filter = 'proximas' | 'todas' | 'realizadas';

const FILTERS = [
  { value: 'proximas', label: 'Próximas' },
  { value: 'todas', label: 'Todas' },
  { value: 'realizadas', label: 'Realizadas' },
] as const;

const EMPTY_COPY: Record<Filter, { title: string; description: string }> = {
  proximas: {
    title: 'Nenhuma entrevista pela frente',
    description:
      'Quando um candidato passar do score mínimo, o horário aparece aqui. Veja "Todas" para o histórico.',
  },
  todas: {
    title: 'A agenda está vazia',
    description:
      'As entrevistas são marcadas sozinhas quando um candidato passa do score mínimo da vaga.',
  },
  realizadas: {
    title: 'Nenhuma entrevista realizada',
    description:
      'Use o botão "Realizada" de cada entrevista para registrar que ela aconteceu.',
  },
};

function applyFilter(items: Interview[], filter: Filter, now: number) {
  if (filter === 'realizadas') return items.filter((i) => i.done);
  if (filter === 'proximas')
    return items.filter((i) => new Date(i.endsAt).getTime() >= now);
  return items;
}

function groupByDay(items: Interview[]) {
  const sorted = [...items].sort(
    (a, b) =>
      new Date(a.scheduledAt).getTime() - new Date(b.scheduledAt).getTime(),
  );
  const groups = new Map<string, Interview[]>();
  for (const item of sorted) {
    const key = dayKey(item.scheduledAt);
    const list = groups.get(key);
    if (list) list.push(item);
    else groups.set(key, [item]);
  }
  return [...groups.entries()];
}

/** Target of /agenda#entrevista-{id}, without the "#". */
function useTargetId(): number | null {
  const hash = useLocation({ select: (l) => l.hash });
  const match = /^#?entrevista-(\d+)$/.exec(hash ?? '');
  return match ? Number(match[1]) : null;
}

export function AgendaPage() {
  const interviews = useInterviews();
  usePageTitle('Agenda');
  const targetId = useTargetId();
  const [filter, setFilter] = useState<Filter>(targetId ? 'todas' : 'proximas');
  const [now] = useState(() => Date.now());
  const todayKey = dayKey(new Date(now));

  const all = interviews.data ?? [];
  const groups = useMemo(
    () => groupByDay(applyFilter(all, filter, now)),
    [all, filter, now],
  );
  const counts = useMemo(
    () => ({
      proximas: applyFilter(all, 'proximas', now).length,
      todas: all.length,
      realizadas: applyFilter(all, 'realizadas', now).length,
    }),
    [all, now],
  );

  // Once the list is on screen, bring the linked interview into view.
  const loaded = interviews.isSuccess;
  useEffect(() => {
    if (!loaded || targetId === null) return;
    const element = document.getElementById(`entrevista-${targetId}`);
    if (!element) return;
    const reduce = window.matchMedia(
      '(prefers-reduced-motion: reduce)',
    ).matches;
    element.scrollIntoView({
      behavior: reduce ? 'auto' : 'smooth',
      block: 'center',
    });
  }, [loaded, targetId]);

  return (
    <div className="flex flex-col gap-8 pt-6 md:pt-10">
      <PageHeader
        title="Agenda"
        description="Entrevistas de segunda a sexta, 08:00–12:00 e 13:30–18:00, no horário de Brasília (GMT-3). Cada uma dura uma hora."
      />

      <section
        aria-labelledby="agenda-list-title"
        className="flex flex-col gap-5"
      >
        <div className="flex flex-wrap items-center justify-between gap-3">
          <h2 id="agenda-list-title" className="sr-only">
            Entrevistas
          </h2>
          <Segmented
            value={filter}
            onChange={setFilter}
            layoutId="agenda-filter"
            aria-label="Filtrar entrevistas"
            options={FILTERS.map((f) => ({
              value: f.value,
              label: (
                <>
                  {f.label}
                  {interviews.isSuccess && (
                    <span className="ml-1 text-muted-foreground tabular-nums">
                      {counts[f.value]}
                    </span>
                  )}
                </>
              ),
            }))}
          />
          {interviews.isSuccess && all.length > 0 && (
            <p className="text-sm text-muted-foreground">
              {plural(all.length, 'entrevista marcada', 'entrevistas marcadas')}
            </p>
          )}
        </div>

        {interviews.isPending ? (
          <div
            className="flex flex-col gap-3"
            role="status"
            aria-busy="true"
            aria-label="Carregando agenda"
          >
            <Skeleton className="h-5 w-52" />
            {[0, 1, 2].map((i) => (
              <Skeleton key={i} className="h-20 w-full rounded-2xl" />
            ))}
          </div>
        ) : interviews.isError && !interviews.data ? (
          <QueryError
            title="Não deu para carregar a agenda"
            error={interviews.error}
            onRetry={() => void interviews.refetch()}
          />
        ) : groups.length === 0 ? (
          <Empty className="rounded-2xl border border-dashed bg-card/50 py-14">
            <EmptyHeader>
              <EmptyMedia variant="icon">
                <CalendarXIcon />
              </EmptyMedia>
              <EmptyTitle>{EMPTY_COPY[filter].title}</EmptyTitle>
              <EmptyDescription>
                {EMPTY_COPY[filter].description}
              </EmptyDescription>
            </EmptyHeader>
          </Empty>
        ) : (
          <div className="flex flex-col gap-8">
            {groups.map(([key, items]) => (
              <section
                key={key}
                aria-label={formatDayHeader(items[0].scheduledAt)}
                className="flex flex-col gap-3"
              >
                <h3 className="flex items-baseline gap-2 font-heading text-base font-semibold">
                  {formatDayHeader(items[0].scheduledAt)}
                  {key === todayKey && (
                    <span className="rounded-full bg-secondary px-2 py-0.5 text-xs font-medium text-secondary-foreground">
                      Hoje
                    </span>
                  )}
                  <span className="ml-auto text-xs font-normal text-muted-foreground">
                    {plural(items.length, 'entrevista', 'entrevistas')}
                  </span>
                </h3>
                <ul className="flex flex-col gap-2">
                  {items.map((interview) => (
                    <InterviewItem
                      key={interview.id}
                      interview={interview}
                      highlighted={interview.id === targetId}
                      past={new Date(interview.endsAt).getTime() < now}
                    />
                  ))}
                </ul>
              </section>
            ))}
          </div>
        )}
      </section>
    </div>
  );
}
