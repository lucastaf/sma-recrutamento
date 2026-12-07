import { Link } from '@tanstack/react-router';
import { CompassIcon } from 'lucide-react';
import { buttonVariants } from '@/components/ui/button';
import {
  Empty,
  EmptyContent,
  EmptyDescription,
  EmptyHeader,
  EmptyMedia,
  EmptyTitle,
} from '@/components/ui/empty';

/** Friendly dead end: says what is missing and offers the way back. */
export function NotFoundState({
  title = 'Página não encontrada',
  description = 'Esse endereço não existe ou mudou de lugar.',
  backTo = '/vagas',
  backLabel = 'Ir para as vagas',
}: {
  title?: string;
  description?: string;
  backTo?: '/vagas' | '/agenda';
  backLabel?: string;
}) {
  return (
    <Empty className="mt-[8vh] py-16">
      <EmptyHeader>
        <EmptyMedia variant="icon" className="size-12 rounded-2xl">
          <CompassIcon className="size-6" />
        </EmptyMedia>
        <EmptyTitle className="font-heading text-2xl font-semibold">
          {title}
        </EmptyTitle>
        <EmptyDescription>{description}</EmptyDescription>
      </EmptyHeader>
      <EmptyContent>
        <Link to={backTo} className={buttonVariants({ variant: 'outline' })}>
          {backLabel}
        </Link>
      </EmptyContent>
    </Empty>
  );
}
