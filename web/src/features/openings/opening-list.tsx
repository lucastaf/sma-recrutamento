import { Link } from '@tanstack/react-router';
import { ChevronRightIcon } from 'lucide-react';
import type { ReactNode } from 'react';
import { OpeningStatusBadge } from '@/components/tone-badge';
import { Skeleton } from '@/components/ui/skeleton';
import type { OpeningSummary } from '@/lib/api-types';
import { formatDate } from '@/lib/format';
import { InterviewUsage } from './interview-usage';

function Stat({ label, children }: { label: string; children: ReactNode }) {
  return (
    <div className="flex min-w-0 flex-col gap-1">
      <span className="text-xs text-muted-foreground">{label}</span>
      {children}
    </div>
  );
}

function OpeningRow({ opening }: { opening: OpeningSummary }) {
  return (
    <li className="group relative grid gap-3 px-4 py-4 transition-colors hover:bg-muted/40 has-focus-visible:bg-muted/40 md:grid-cols-[minmax(0,1fr)_6rem_6rem_7rem_auto] md:items-center md:gap-6 md:px-5">
      <div className="flex min-w-0 flex-col gap-1">
        <div className="flex items-center gap-2">
          <Link
            to="/vagas/$openingId"
            params={{ openingId: String(opening.id) }}
            className="truncate font-heading text-base font-semibold outline-none after:absolute after:inset-0 after:rounded-[inherit] focus-visible:after:ring-3 focus-visible:after:ring-ring/50 focus-visible:after:ring-inset"
          >
            {opening.title}
          </Link>
          <OpeningStatusBadge open={opening.open} />
        </div>
        <span className="text-xs text-muted-foreground">
          Criada em {formatDate(opening.createdAt)}
        </span>
      </div>
      <div className="grid grid-cols-3 gap-4 md:contents">
        <Stat label="Score mínimo">
          <span className="text-sm font-semibold tabular-nums">
            {opening.minScore}
          </span>
        </Stat>
        <Stat label="Candidaturas">
          <span className="text-sm font-semibold tabular-nums">
            {opening.candidateCount}
          </span>
        </Stat>
        <Stat label="Entrevistas">
          <InterviewUsage
            used={opening.interviewCount}
            max={opening.maxInterviews}
          />
        </Stat>
      </div>
      <ChevronRightIcon
        aria-hidden
        className="hidden size-4 text-muted-foreground transition-transform group-hover:translate-x-0.5 md:block"
      />
    </li>
  );
}

export function OpeningList({ openings }: { openings: OpeningSummary[] }) {
  return (
    <ul className="divide-y overflow-hidden rounded-2xl border bg-card shadow-(--shadow-float)">
      {openings.map((opening) => (
        <OpeningRow key={opening.id} opening={opening} />
      ))}
    </ul>
  );
}

export function OpeningListSkeleton() {
  return (
    <div
      className="flex flex-col divide-y rounded-2xl border bg-card"
      role="status"
      aria-busy="true"
      aria-label="Carregando vagas"
    >
      {[0, 1, 2].map((i) => (
        <div key={i} className="flex items-center gap-6 px-5 py-5">
          <div className="flex flex-1 flex-col gap-2">
            <Skeleton className="h-5 w-2/5" />
            <Skeleton className="h-3 w-28" />
          </div>
          <Skeleton className="hidden h-8 w-16 md:block" />
          <Skeleton className="hidden h-8 w-16 md:block" />
          <Skeleton className="hidden h-8 w-20 md:block" />
        </div>
      ))}
    </div>
  );
}
