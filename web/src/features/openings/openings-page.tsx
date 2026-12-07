import { BriefcaseBusinessIcon, PlusIcon } from 'lucide-react';
import { useState } from 'react';
import { PageHeader } from '@/components/page-header';
import { QueryError } from '@/components/query-error';
import { Button } from '@/components/ui/button';
import {
  Empty,
  EmptyContent,
  EmptyDescription,
  EmptyHeader,
  EmptyMedia,
  EmptyTitle,
} from '@/components/ui/empty';
import { plural } from '@/lib/format';
import { usePageTitle } from '@/lib/use-page-title';
import { OpeningFormDialog } from './opening-form-dialog';
import { OpeningList, OpeningListSkeleton } from './opening-list';
import { useOpenings } from './queries';

export function OpeningsPage() {
  const openings = useOpenings();
  usePageTitle('Vagas');
  const [creating, setCreating] = useState(false);
  const list = openings.data ?? [];
  const openCount = list.filter((o) => o.open).length;

  return (
    <div className="flex flex-col gap-8 pt-6 md:pt-10">
      <PageHeader
        title="Vagas"
        description="Cadastre vagas, receba currículos e acompanhe quem chega à entrevista."
        actions={
          <Button size="lg" onClick={() => setCreating(true)}>
            <PlusIcon data-icon="inline-start" />
            Nova vaga
          </Button>
        }
      />

      <section aria-labelledby="openings-title" className="flex flex-col gap-3">
        <div className="flex items-baseline justify-between gap-3">
          <h2 id="openings-title" className="text-lg font-semibold">
            Todas as vagas
          </h2>
          {openings.isSuccess && list.length > 0 && (
            <p className="text-sm text-muted-foreground">
              {plural(openCount, 'aberta', 'abertas')} de {list.length}
            </p>
          )}
        </div>

        {openings.isPending ? (
          <OpeningListSkeleton />
        ) : openings.isError && !openings.data ? (
          <QueryError
            title="Não deu para carregar as vagas"
            error={openings.error}
            onRetry={() => void openings.refetch()}
          />
        ) : list.length === 0 ? (
          <Empty className="rounded-2xl border border-dashed bg-card/50 py-14">
            <EmptyHeader>
              <EmptyMedia variant="icon">
                <BriefcaseBusinessIcon />
              </EmptyMedia>
              <EmptyTitle>Nenhuma vaga ainda</EmptyTitle>
              <EmptyDescription>
                Crie a primeira vaga para começar a receber currículos.
              </EmptyDescription>
            </EmptyHeader>
            <EmptyContent>
              <Button onClick={() => setCreating(true)}>
                <PlusIcon data-icon="inline-start" />
                Nova vaga
              </Button>
            </EmptyContent>
          </Empty>
        ) : (
          <OpeningList openings={list} />
        )}
      </section>

      <OpeningFormDialog open={creating} onOpenChange={setCreating} />
    </div>
  );
}
