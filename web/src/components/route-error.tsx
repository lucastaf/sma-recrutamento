import type { ErrorComponentProps } from '@tanstack/react-router';
import { RotateCwIcon, TriangleAlertIcon } from 'lucide-react';
import { Button } from '@/components/ui/button';
import {
  Empty,
  EmptyContent,
  EmptyDescription,
  EmptyHeader,
  EmptyMedia,
  EmptyTitle,
} from '@/components/ui/empty';

/** Top-level error boundary: an unexpected failure while rendering a page. */
export function RouteError({ error, reset }: ErrorComponentProps) {
  return (
    <Empty className="mt-[8vh] py-16">
      <EmptyHeader>
        <EmptyMedia
          variant="icon"
          className="size-12 rounded-2xl bg-destructive-soft text-destructive"
        >
          <TriangleAlertIcon className="size-6" />
        </EmptyMedia>
        <EmptyTitle className="font-heading text-2xl font-semibold">
          Esta tela encontrou um erro
        </EmptyTitle>
        <EmptyDescription>
          Algo inesperado aconteceu ao montar a página. Tente de novo; se o erro
          continuar, recarregue o navegador.
        </EmptyDescription>
        {error instanceof Error && error.message && (
          <code className="mt-2 max-w-full rounded-md bg-muted px-2 py-1 text-xs break-all text-muted-foreground">
            {error.message}
          </code>
        )}
      </EmptyHeader>
      <EmptyContent className="flex-row justify-center">
        <Button variant="outline" onClick={reset}>
          Tentar de novo
        </Button>
        <Button onClick={() => window.location.reload()}>
          <RotateCwIcon data-icon="inline-start" />
          Recarregar
        </Button>
      </EmptyContent>
    </Empty>
  );
}
