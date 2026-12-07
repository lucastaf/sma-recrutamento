import { Link } from '@tanstack/react-router';
import { useId } from 'react';
import { toast } from 'sonner';
import { Switch } from '@/components/ui/switch';
import { errorMessage } from '@/lib/api-client';
import type { Interview } from '@/lib/api-types';
import { formatTimeRange } from '@/lib/format';
import { cn } from '@/lib/utils';
import { useSetInterviewDone } from './queries';

export function InterviewItem({
  interview,
  highlighted,
  past,
}: {
  interview: Interview;
  highlighted: boolean;
  past: boolean;
}) {
  const switchId = useId();
  const setDone = useSetInterviewDone();

  const toggle = (done: boolean) =>
    setDone.mutate(
      { id: interview.id, done },
      {
        onSuccess: (updated) =>
          toast.success(
            updated.done
              ? 'Entrevista marcada como realizada'
              : 'Entrevista marcada como não realizada',
            {
              description: `${updated.candidate.name}, ${formatTimeRange(updated.scheduledAt, updated.endsAt)}`,
            },
          ),
        onError: (error) =>
          toast.error(
            errorMessage(error, 'Não foi possível atualizar a entrevista.'),
          ),
      },
    );

  return (
    <li
      id={`entrevista-${interview.id}`}
      data-highlighted={highlighted}
      className={cn(
        'grid scroll-mt-24 grid-cols-[auto_minmax(0,1fr)] gap-x-4 gap-y-3 rounded-2xl border bg-card p-4 sm:grid-cols-[7rem_minmax(0,1fr)_auto] sm:items-center',
        interview.done && 'bg-card/60',
      )}
    >
      <div className="flex flex-col">
        <span
          className={cn(
            'font-heading text-lg font-semibold whitespace-nowrap tabular-nums',
            past && !interview.done && 'text-muted-foreground',
          )}
        >
          {formatTimeRange(interview.scheduledAt, interview.endsAt)}
        </span>
      </div>
      <div className="flex min-w-0 flex-col gap-0.5">
        <Link
          to="/vagas/$openingId/candidatos/$candidateId"
          params={{
            openingId: String(interview.opening.id),
            candidateId: String(interview.candidate.id),
          }}
          className="truncate font-medium hover:underline hover:underline-offset-4 focus-visible:rounded-sm focus-visible:ring-3 focus-visible:ring-ring/50 focus-visible:outline-none"
        >
          {interview.candidate.name}
        </Link>
        <Link
          to="/vagas/$openingId"
          params={{ openingId: String(interview.opening.id) }}
          className="truncate text-sm text-muted-foreground hover:text-foreground hover:underline hover:underline-offset-4 focus-visible:rounded-sm focus-visible:ring-3 focus-visible:ring-ring/50 focus-visible:outline-none"
        >
          {interview.opening.title}
        </Link>
      </div>
      <label
        htmlFor={switchId}
        className="col-span-2 flex cursor-pointer items-center justify-between gap-3 rounded-xl bg-muted/60 px-3 py-2 sm:col-span-1 sm:justify-end sm:bg-transparent sm:p-0"
      >
        <span
          className={cn(
            'text-sm',
            interview.done
              ? 'font-medium text-success'
              : 'text-muted-foreground',
          )}
        >
          {interview.done ? 'Realizada' : 'Não realizada'}
        </span>
        <Switch
          id={switchId}
          checked={interview.done}
          onCheckedChange={(checked) => toggle(checked)}
          aria-label={`Entrevista de ${interview.candidate.name} realizada`}
        />
      </label>
    </li>
  );
}
