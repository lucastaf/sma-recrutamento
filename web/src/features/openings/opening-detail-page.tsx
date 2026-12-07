import { Link } from '@tanstack/react-router';
import type { ReactNode } from 'react';
import { NotFoundState } from '@/components/not-found-state';
import { PageHeader } from '@/components/page-header';
import { QueryError } from '@/components/query-error';
import { OpeningStatusBadge } from '@/components/tone-badge';
import {
  Breadcrumb,
  BreadcrumbItem,
  BreadcrumbLink,
  BreadcrumbList,
  BreadcrumbPage,
  BreadcrumbSeparator,
} from '@/components/ui/breadcrumb';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Skeleton } from '@/components/ui/skeleton';
import { ApiError } from '@/lib/api-client';
import type { OpeningDetail } from '@/lib/api-types';
import { formatDate } from '@/lib/format';
import { usePageTitle } from '@/lib/use-page-title';
import { CandidatesSection } from '../candidates/candidates-section';
import { InterviewUsage } from './interview-usage';
import { OpeningActions } from './opening-actions';
import { useOpening } from './queries';
import { RequisiteWeights } from './requisite-weights';

function OpeningBreadcrumb({ title }: { title?: string }) {
  return (
    <Breadcrumb>
      <BreadcrumbList>
        <BreadcrumbItem>
          <BreadcrumbLink render={<Link to="/vagas" />}>Vagas</BreadcrumbLink>
        </BreadcrumbItem>
        <BreadcrumbSeparator />
        <BreadcrumbItem>
          <BreadcrumbPage className="max-w-[40ch] truncate">
            {title ?? 'Vaga'}
          </BreadcrumbPage>
        </BreadcrumbItem>
      </BreadcrumbList>
    </Breadcrumb>
  );
}

function Fact({ label, children }: { label: string; children: ReactNode }) {
  return (
    <div className="flex items-center justify-between gap-4 py-3 first:pt-0 last:pb-0">
      <dt className="text-sm text-muted-foreground">{label}</dt>
      <dd className="text-right text-sm font-medium tabular-nums">
        {children}
      </dd>
    </div>
  );
}

function OpeningFacts({ opening }: { opening: OpeningDetail }) {
  return (
    <Card className="rounded-2xl">
      <CardHeader>
        <CardTitle className="font-heading text-base">Regras da vaga</CardTitle>
      </CardHeader>
      <CardContent>
        <dl className="flex flex-col divide-y">
          <Fact label="Score mínimo">
            <span className="flex items-center gap-2">
              <span
                aria-hidden
                className="h-3.5 w-0.5 rounded-full bg-signal"
              />
              {opening.minScore}
            </span>
          </Fact>
          <Fact label="Entrevistas usadas">
            <InterviewUsage
              used={opening.interviewCount}
              max={opening.maxInterviews}
              className="items-end"
            />
          </Fact>
          <Fact label="Candidaturas">{opening.candidateCount}</Fact>
          <Fact label="Criada em">{formatDate(opening.createdAt)}</Fact>
        </dl>
        <p className="mt-4 text-xs text-pretty text-muted-foreground">
          Avança para entrevista quem tiver score final maior que o mínimo. Toda
          entrevista marcada conta para o limite, realizada ou não.
        </p>
      </CardContent>
    </Card>
  );
}

export function OpeningDetailPage({ openingId }: { openingId: number }) {
  const opening = useOpening(openingId);
  usePageTitle(opening.data?.title ?? 'Vaga');

  if (opening.isPending) {
    return (
      <div className="flex flex-col gap-8 pt-6" aria-busy="true">
        <Skeleton className="h-4 w-40" />
        <Skeleton className="h-10 w-2/3 max-w-lg" />
        <div className="grid gap-6 md:grid-cols-[minmax(0,1fr)_20rem]">
          <Skeleton className="h-72 rounded-2xl" />
          <Skeleton className="h-56 rounded-2xl" />
        </div>
      </div>
    );
  }

  const data = opening.data;
  if (!data) {
    if (opening.error instanceof ApiError && opening.error.status === 404) {
      return (
        <NotFoundState
          title="Vaga não encontrada"
          description="Ela pode ter sido excluída. Volte para a lista e escolha outra."
          backTo="/vagas"
          backLabel="Ver vagas"
        />
      );
    }
    return (
      <div className="flex flex-col gap-6 pt-6">
        <OpeningBreadcrumb />
        <QueryError
          title="Não deu para abrir a vaga"
          error={opening.error}
          onRetry={() => void opening.refetch()}
        />
      </div>
    );
  }

  return (
    <div className="flex flex-col gap-10 pt-6">
      <div className="flex flex-col gap-4">
        <OpeningBreadcrumb title={data.title} />
        <PageHeader
          title={data.title}
          badges={<OpeningStatusBadge open={data.open} />}
          actions={<OpeningActions opening={data} />}
        />
      </div>

      <div className="grid items-start gap-6 md:grid-cols-[minmax(0,1fr)_20rem]">
        <Card className="rounded-2xl">
          <CardContent className="flex flex-col gap-8">
            <section
              aria-labelledby="description-title"
              className="flex flex-col gap-2"
            >
              <h2 id="description-title" className="text-base font-semibold">
                Descrição
              </h2>
              <p className="max-w-[72ch] text-pretty whitespace-pre-line text-muted-foreground">
                {data.description}
              </p>
            </section>
            <section
              aria-labelledby="requisites-title"
              className="flex flex-col gap-3"
            >
              <div className="flex flex-col gap-1">
                <h2 id="requisites-title" className="text-base font-semibold">
                  Requisitos
                </h2>
                <p className="text-sm text-muted-foreground">
                  Quanto cada requisito pesa no score textual.
                </p>
              </div>
              <RequisiteWeights requisites={data.requisites} />
            </section>
          </CardContent>
        </Card>
        <OpeningFacts opening={data} />
      </div>

      <CandidatesSection opening={data} />
    </div>
  );
}
