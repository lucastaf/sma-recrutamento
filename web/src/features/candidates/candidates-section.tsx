import { FileUpIcon, InboxIcon, LockIcon } from 'lucide-react';
import { useState } from 'react';
import { QueryError } from '@/components/query-error';
import { ReloadHint } from '@/components/reload-hint';
import { Button } from '@/components/ui/button';
import {
  Empty,
  EmptyDescription,
  EmptyHeader,
  EmptyMedia,
  EmptyTitle,
} from '@/components/ui/empty';
import type { OpeningDetail } from '@/lib/api-types';
import { plural } from '@/lib/format';
import { ApplyDialog } from './apply-dialog';
import { CandidateTable, CandidateTableSkeleton } from './candidate-table';
import { useCandidates } from './queries';

/** "Candidaturas" block of the opening page: list, processing hint and the upload entry point. */
export function CandidatesSection({ opening }: { opening: OpeningDetail }) {
  const candidates = useCandidates(opening.id);
  const [applying, setApplying] = useState(false);
  const list = candidates.data ?? [];
  const processing = list.filter((c) => c.status === 'EM_ANDAMENTO').length;

  return (
    <section aria-labelledby="candidates-title" className="flex flex-col gap-4">
      <div className="flex flex-col gap-3 sm:flex-row sm:items-end sm:justify-between">
        <div className="flex flex-col gap-1">
          <h2 id="candidates-title" className="text-xl font-semibold">
            Candidaturas
          </h2>
          <p className="text-sm text-muted-foreground">
            {candidates.isSuccess
              ? list.length > 0
                ? `${plural(list.length, 'candidatura', 'candidaturas')}, mais recentes primeiro.`
                : 'Nenhum currículo enviado ainda.'
              : 'Currículos enviados para esta vaga.'}
          </p>
        </div>
        <div className="flex flex-col gap-1.5 sm:items-end">
          <Button
            onClick={() => setApplying(true)}
            disabled={!opening.open}
            aria-describedby={opening.open ? undefined : 'apply-closed-hint'}
          >
            <FileUpIcon data-icon="inline-start" />
            Enviar currículo
          </Button>
          {!opening.open && (
            <p
              id="apply-closed-hint"
              className="flex items-center gap-1.5 text-xs text-muted-foreground"
            >
              <LockIcon aria-hidden className="size-3" />
              Vaga fechada: abra a vaga para receber currículos.
            </p>
          )}
        </div>
      </div>

      {processing > 0 && (
        <ReloadHint
          title={
            processing === 1
              ? '1 candidatura em processamento'
              : `${processing} candidaturas em processamento`
          }
          onReload={() => void candidates.refetch()}
          reloading={candidates.isFetching}
        />
      )}

      {candidates.isPending ? (
        <CandidateTableSkeleton />
      ) : candidates.isError && !candidates.data ? (
        <QueryError
          title="Não deu para carregar as candidaturas"
          error={candidates.error}
          onRetry={() => void candidates.refetch()}
        />
      ) : list.length === 0 ? (
        <Empty className="rounded-2xl border border-dashed bg-card/50 py-10">
          <EmptyHeader>
            <EmptyMedia variant="icon">
              <InboxIcon />
            </EmptyMedia>
            <EmptyTitle>Sem candidaturas</EmptyTitle>
            <EmptyDescription>
              {opening.open
                ? 'Envie o primeiro currículo. O processo segue sozinho a partir daí.'
                : 'Esta vaga está fechada. Abra a vaga para receber currículos.'}
            </EmptyDescription>
          </EmptyHeader>
        </Empty>
      ) : (
        <CandidateTable
          openingId={opening.id}
          candidates={list}
          minScore={opening.minScore}
        />
      )}

      <ApplyDialog
        openingId={opening.id}
        openingTitle={opening.title}
        open={applying}
        onOpenChange={setApplying}
      />
    </section>
  );
}
