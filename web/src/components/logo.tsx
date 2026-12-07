import { cn } from '@/lib/utils';

/**
 * Wordmark: the four agents as a pipeline of nodes (extraction → analysis →
 * scheduling → communication) inside a rounded tile. The amber edge is the
 * decision step, from analysis to scheduling. Next to it, "Recruta" and a small "SMA".
 */
export function Logo({ className }: { className?: string }) {
  return (
    <span className={cn('flex items-center gap-2', className)}>
      <svg
        viewBox="0 0 32 32"
        className="size-8 shrink-0"
        aria-hidden
        focusable="false"
      >
        <rect width="32" height="32" rx="9" className="fill-primary" />
        <path
          d="M10 10h12M22 22H10"
          className="stroke-primary-foreground/55"
          strokeWidth="1.8"
          strokeLinecap="round"
          fill="none"
        />
        <path
          d="M22 10v12"
          className="stroke-signal"
          strokeWidth="1.8"
          strokeLinecap="round"
        />
        <circle cx="10" cy="10" r="2.8" className="fill-primary-foreground" />
        <circle cx="22" cy="10" r="2.8" className="fill-primary-foreground" />
        <circle cx="22" cy="22" r="2.8" className="fill-primary-foreground" />
        <circle cx="10" cy="22" r="2.8" className="fill-primary-foreground" />
      </svg>
      <span className="flex items-baseline gap-1.5">
        <span className="font-heading text-lg font-semibold tracking-[-0.03em]">
          Recruta
        </span>
        <span className="rounded-md bg-secondary px-1.5 py-px font-heading text-[0.7rem] font-semibold text-secondary-foreground">
          SMA
        </span>
      </span>
    </span>
  );
}
