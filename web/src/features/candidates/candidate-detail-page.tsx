import { Link } from '@tanstack/react-router';
import { DownloadIcon, MailIcon } from 'lucide-react';
import { NotFoundState } from '@/components/not-found-state';
import { PageHeader } from '@/components/page-header';
import { QueryError } from '@/components/query-error';
import { CandidateStatusBadge, OutcomeBadge } from '@/components/tone-badge';
import {
  Breadcrumb,
  BreadcrumbItem,
  BreadcrumbLink,
  BreadcrumbList,
  BreadcrumbPage,
  BreadcrumbSeparator,
} from '@/components/ui/breadcrumb';
import { buttonVariants } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import { ApiError, resumeUrl } from '@/lib/api-client';
import type { CandidateDetail } from '@/lib/api-types';
import { formatDateTime } from '@/lib/format';
import { usePageTitle } from '@/lib/use-page-title';
import { InterviewCard } from './interview-card';
import { NotificationsCard } from './notifications-card';
import { OutcomeCallout } from './outcome-callout';
import { useCandidate } from './queries';
import { ResumeTextCard } from './resume-text-card';
import { AnalysisDetails, ScoresCard } from './scores-card';

function CandidateBreadcrumb({
  openingId,
  openingTitle,
  name,
}: {
  openingId: number;
  openingTitle?: string;
  name?: string;
}) {
  return (
    <Breadcrumb>
      <BreadcrumbList>
        <BreadcrumbItem>
          <BreadcrumbLink render={<Link to="/vagas" />}>Vagas</BreadcrumbLink>
        </BreadcrumbItem>
        <BreadcrumbSeparator />
        <BreadcrumbItem>
          <BreadcrumbLink
            className="max-w-[28ch] truncate"
            render={
              <Link
                to="/vagas/$openingId"
                params={{ openingId: String(openingId) }}
              />
            }
          >
            {openingTitle ?? 'Vaga'}
          </BreadcrumbLink>
        </BreadcrumbItem>
        <BreadcrumbSeparator />
        <BreadcrumbItem>
          <BreadcrumbPage className="max-w-[28ch] truncate">
            {name ?? 'Candidatura'}
          </BreadcrumbPage>
        </BreadcrumbItem>
      </BreadcrumbList>
    </Breadcrumb>
  );
}

function CandidateBody({
  candidate,
  onReload,
  reloading,
}: {
  candidate: CandidateDetail;
  onReload: () => void;
  reloading: boolean;
}) {
  return (
    <div className="flex flex-col gap-8">
      <PageHeader
        title={candidate.name}
        badges={
          <span className="flex flex-wrap gap-1.5">
            <CandidateStatusBadge status={candidate.status} />
            {candidate.outcome !== 'PROCESSING' && (
              <OutcomeBadge outcome={candidate.outcome} />
            )}
          </span>
        }
        description={
          <span className="flex flex-wrap items-center gap-x-4 gap-y-1">
            <a
              href={`mailto:${candidate.email}`}
              className="inline-flex items-center gap-1.5 rounded-sm hover:text-foreground hover:underline hover:underline-offset-4 focus-visible:ring-3 focus-visible:ring-ring/50 focus-visible:outline-none"
            >
              <MailIcon aria-hidden className="size-4" />
              {candidate.email}
            </a>
            <span>Enviado em {formatDateTime(candidate.appliedAt)}</span>
          </span>
        }
        actions={
          <a
            href={resumeUrl(candidate.id)}
            download
            className={buttonVariants({ variant: 'outline' })}
          >
            <DownloadIcon data-icon="inline-start" />
            Baixar currículo (PDF)
          </a>
        }
      />

      <OutcomeCallout
        outcome={candidate.outcome}
        onReload={onReload}
        reloading={reloading}
      />

      <div className="grid items-start gap-6 md:grid-cols-[minmax(0,1fr)_20rem]">
        <div className="flex min-w-0 flex-col gap-6">
          <ScoresCard
            analysis={candidate.analysis}
            outcome={candidate.outcome}
            fallbackMinScore={candidate.opening.minScore}
          />
          {candidate.analysis && (
            <AnalysisDetails analysis={candidate.analysis} />
          )}
        </div>
        <div className="flex flex-col gap-6 md:sticky md:top-20">
          <InterviewCard
            interview={candidate.interview}
            outcome={candidate.outcome}
          />
        </div>
      </div>

      <NotificationsCard notifications={candidate.notifications} />
      <ResumeTextCard text={candidate.resumeText} />
    </div>
  );
}

export function CandidateDetailPage({
  openingId,
  candidateId,
}: {
  openingId: number;
  candidateId: number;
}) {
  const candidate = useCandidate(candidateId);
  usePageTitle(candidate.data?.name ?? 'Candidatura');
  const data = candidate.data;

  if (
    !data &&
    candidate.error instanceof ApiError &&
    candidate.error.status === 404
  ) {
    return (
      <NotFoundState
        title="Candidatura não encontrada"
        description="Confira o endereço ou volte para a lista de vagas."
      />
    );
  }

  return (
    <div className="flex flex-col gap-4 pt-6">
      <CandidateBreadcrumb
        openingId={data?.opening.id ?? openingId}
        openingTitle={data?.opening.title}
        name={data?.name}
      />
      {candidate.isPending ? (
        <div className="flex flex-col gap-6" aria-busy="true">
          <Skeleton className="h-10 w-72" />
          <Skeleton className="h-16 w-full rounded-2xl" />
          <div className="grid gap-6 md:grid-cols-[minmax(0,1fr)_20rem]">
            <Skeleton className="h-96 rounded-2xl" />
            <Skeleton className="h-48 rounded-2xl" />
          </div>
        </div>
      ) : !data ? (
        <QueryError
          title="Não deu para abrir a candidatura"
          error={candidate.error}
          onRetry={() => void candidate.refetch()}
        />
      ) : (
        <CandidateBody
          candidate={data}
          onReload={() => void candidate.refetch()}
          reloading={candidate.isFetching}
        />
      )}
    </div>
  );
}
