import { RotateCcwIcon, TriangleAlertIcon } from 'lucide-react';
import { Alert, AlertDescription, AlertTitle } from '@/components/ui/alert';
import { Button } from '@/components/ui/button';
import { errorMessage } from '@/lib/api-client';
import { cn } from '@/lib/utils';

/** Inline error for a failed load, with a button to try again. */
export function QueryError({
  title,
  error,
  onRetry,
  className,
}: {
  title: string;
  error: unknown;
  onRetry?: () => void;
  className?: string;
}) {
  return (
    <Alert
      variant="destructive"
      className={cn('rounded-2xl px-4 py-3', className)}
    >
      <TriangleAlertIcon />
      <AlertTitle>{title}</AlertTitle>
      <AlertDescription>
        <p>{errorMessage(error, 'Algo deu errado ao carregar os dados.')}</p>
        {onRetry && (
          <Button
            size="sm"
            variant="outline"
            className="mt-3"
            onClick={onRetry}
          >
            <RotateCcwIcon data-icon="inline-start" />
            Tentar de novo
          </Button>
        )}
      </AlertDescription>
    </Alert>
  );
}
