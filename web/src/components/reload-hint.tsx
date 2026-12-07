import { InfoIcon, RotateCwIcon } from 'lucide-react';
import { Alert, AlertDescription, AlertTitle } from '@/components/ui/alert';
import { Button } from '@/components/ui/button';
import { Spinner } from '@/components/ui/spinner';

/**
 * Shown while a candidate is still being processed. Nothing refreshes on its own:
 * the user decides when to fetch again.
 */
export function ReloadHint({
  title = 'Processando',
  description = 'Os agentes ainda estão trabalhando. A página não se atualiza sozinha: recarregue para ver o resultado.',
  onReload,
  reloading,
}: {
  title?: string;
  description?: string;
  onReload: () => void;
  reloading?: boolean;
}) {
  return (
    <Alert className="rounded-2xl border-info/20 bg-info-soft px-4 py-3 text-info">
      <InfoIcon />
      <AlertTitle>{title}</AlertTitle>
      <AlertDescription className="text-info/85">
        <p>{description}</p>
        <Button
          size="sm"
          variant="outline"
          className="mt-3"
          onClick={onReload}
          disabled={reloading}
        >
          {reloading ? (
            <Spinner data-icon="inline-start" />
          ) : (
            <RotateCwIcon data-icon="inline-start" />
          )}
          Recarregar
        </Button>
      </AlertDescription>
    </Alert>
  );
}
