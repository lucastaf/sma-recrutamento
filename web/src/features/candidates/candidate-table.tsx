import { Link } from '@tanstack/react-router';
import { CandidateStatusBadge, OutcomeBadge } from '@/components/tone-badge';
import { Skeleton } from '@/components/ui/skeleton';
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from '@/components/ui/table';
import type { CandidateSummary } from '@/lib/api-types';
import { formatDateTime, formatScore } from '@/lib/format';
import { cn } from '@/lib/utils';
import { AgentAvatar } from '../agents/agent-avatar';
import { currentAgent } from '../agents/agents';

/** While a candidacy runs, the agent holding it says what it is doing; afterwards, the badges. */
function Situation({ candidate }: { candidate: CandidateSummary }) {
  const agent = currentAgent(candidate.stage);
  if (agent) {
    return (
      <span className="flex items-center gap-2 text-sm">
        <AgentAvatar id={agent.id} state="working" size="sm" />
        <span>
          <span className="font-medium">{agent.name}</span>{' '}
          <span className="text-muted-foreground">está {agent.doing}</span>
        </span>
      </span>
    );
  }
  return (
    <div className="flex flex-wrap gap-1.5">
      <CandidateStatusBadge status={candidate.status} />
      <OutcomeBadge outcome={candidate.outcome} />
    </div>
  );
}

/** Final score, colored by which side of the opening's minimum it landed on. */
function FinalScore({
  score,
  minScore,
}: {
  score: number | null | undefined;
  minScore: number;
}) {
  if (score === null || score === undefined)
    return <span className="text-muted-foreground">—</span>;
  const passed = score > minScore;
  return (
    <span
      className={cn(
        'font-heading font-semibold tabular-nums',
        passed ? 'text-success' : 'text-foreground',
      )}
      title={passed ? 'Acima do mínimo' : 'Igual ou abaixo do mínimo'}
    >
      {formatScore(score)}
    </span>
  );
}

export function CandidateTable({
  openingId,
  candidates,
  minScore,
}: {
  openingId: number;
  candidates: CandidateSummary[];
  minScore: number;
}) {
  return (
    <div className="overflow-hidden rounded-2xl border bg-card">
      <Table>
        <TableHeader>
          <TableRow className="hover:bg-transparent">
            <TableHead className="pl-4">Candidato</TableHead>
            <TableHead className="hidden md:table-cell">Enviado em</TableHead>
            <TableHead>Situação</TableHead>
            <TableHead className="pr-4 text-right">Score final</TableHead>
          </TableRow>
        </TableHeader>
        <TableBody>
          {candidates.map((candidate) => (
            <TableRow
              key={candidate.id}
              className="relative has-focus-visible:bg-muted/50"
            >
              <TableCell className="max-w-64 pl-4">
                <Link
                  to="/vagas/$openingId/candidatos/$candidateId"
                  params={{
                    openingId: String(openingId),
                    candidateId: String(candidate.id),
                  }}
                  className="block truncate font-medium outline-none after:absolute after:inset-0 hover:underline hover:underline-offset-4"
                >
                  {candidate.name}
                </Link>
                <span className="block truncate text-xs text-muted-foreground">
                  {candidate.email}
                </span>
                <span className="block text-xs text-muted-foreground md:hidden">
                  {formatDateTime(candidate.appliedAt)}
                </span>
              </TableCell>
              <TableCell className="hidden text-muted-foreground tabular-nums md:table-cell">
                {formatDateTime(candidate.appliedAt)}
              </TableCell>
              <TableCell>
                <Situation candidate={candidate} />
              </TableCell>
              <TableCell className="pr-4 text-right">
                <FinalScore score={candidate.finalScore} minScore={minScore} />
              </TableCell>
            </TableRow>
          ))}
        </TableBody>
      </Table>
    </div>
  );
}

export function CandidateTableSkeleton() {
  return (
    <div
      className="flex flex-col gap-3 rounded-2xl border bg-card p-4"
      role="status"
      aria-busy="true"
      aria-label="Carregando candidaturas"
    >
      {[0, 1, 2].map((i) => (
        <div key={i} className="flex items-center gap-4">
          <div className="flex flex-1 flex-col gap-1.5">
            <Skeleton className="h-4 w-40" />
            <Skeleton className="h-3 w-56" />
          </div>
          <Skeleton className="h-5 w-24 rounded-full" />
          <Skeleton className="h-5 w-10" />
        </div>
      ))}
    </div>
  );
}
