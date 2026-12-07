import { cn } from '@/lib/utils';

/** Interviews created out of the opening's limit, as "2/5" over a thin bar. */
export function InterviewUsage({
  used,
  max,
  className,
}: {
  used: number;
  max: number;
  className?: string;
}) {
  const full = used >= max;
  const ratio = max > 0 ? Math.min(1, used / max) : 0;
  return (
    <div className={cn('flex flex-col gap-1.5', className)}>
      <span className="text-sm tabular-nums">
        <span className={cn('font-semibold', full && 'text-warning')}>
          {used}
        </span>
        <span className="text-muted-foreground">/{max}</span>
        <span className="sr-only"> entrevistas usadas do limite</span>
      </span>
      <span
        aria-hidden
        className="block h-1 w-16 overflow-hidden rounded-full bg-muted"
      >
        <span
          className={cn(
            'block h-full rounded-full',
            full ? 'bg-warning' : 'bg-primary',
          )}
          style={{ width: `${ratio * 100}%` }}
        />
      </span>
    </div>
  );
}
