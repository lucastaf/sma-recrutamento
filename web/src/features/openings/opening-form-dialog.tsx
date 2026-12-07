import { useNavigate } from '@tanstack/react-router';
import { useId } from 'react';
import { toast } from 'sonner';
import { Button } from '@/components/ui/button';
import {
  Dialog,
  DialogClose,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog';
import { Spinner } from '@/components/ui/spinner';
import { errorMessage } from '@/lib/api-client';
import type { OpeningDetail } from '@/lib/api-types';
import { applyFieldErrors } from '@/lib/form-errors';
import { OpeningForm, useOpeningForm } from './opening-form';
import {
  emptyOpening,
  OPENING_FIELDS,
  type OpeningFormValues,
  toFormValues,
  toOpeningInput,
} from './opening-schema';
import { useCreateOpening, useUpdateOpening } from './queries';

interface OpeningFormDialogProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  /** Present when editing. */
  opening?: OpeningDetail;
}

/** Create or edit an opening. The popup unmounts when closed, so every opening starts from fresh values. */
export function OpeningFormDialog({
  open,
  onOpenChange,
  opening,
}: OpeningFormDialogProps) {
  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="max-h-[calc(100svh-2rem)] grid-rows-[auto_minmax(0,1fr)_auto] gap-5 p-5 sm:max-w-2xl">
        <OpeningFormBody opening={opening} onDone={() => onOpenChange(false)} />
      </DialogContent>
    </Dialog>
  );
}

function OpeningFormBody({
  opening,
  onDone,
}: {
  opening?: OpeningDetail;
  onDone: () => void;
}) {
  const formId = useId();
  const navigate = useNavigate();
  const form = useOpeningForm(opening ? toFormValues(opening) : emptyOpening);
  const create = useCreateOpening();
  const update = useUpdateOpening(opening?.id ?? 0);
  const pending = create.isPending || update.isPending;

  const onError = (error: unknown) => {
    const leftovers = applyFieldErrors(error, form.setError, OPENING_FIELDS);
    toast.error(errorMessage(error, 'Não foi possível salvar a vaga.'), {
      description: leftovers.length > 0 ? leftovers.join(' ') : undefined,
    });
  };

  const submit = (values: OpeningFormValues) => {
    const input = toOpeningInput(values);
    if (opening) {
      update.mutate(input, {
        onSuccess: () => {
          toast.success('Vaga atualizada');
          onDone();
        },
        onError,
      });
    } else {
      create.mutate(input, {
        onSuccess: (created) => {
          toast.success('Vaga criada');
          onDone();
          void navigate({
            to: '/vagas/$openingId',
            params: { openingId: String(created.id) },
          });
        },
        onError,
      });
    }
  };

  return (
    <>
      <DialogHeader>
        <DialogTitle className="text-lg font-semibold">
          {opening ? 'Editar vaga' : 'Nova vaga'}
        </DialogTitle>
        <DialogDescription>
          {opening
            ? 'As mudanças valem para os próximos currículos. Análises já feitas não são refeitas.'
            : 'Defina o que a vaga pede e a régua para chamar alguém para entrevista.'}
        </DialogDescription>
      </DialogHeader>
      <div className="-mx-5 overflow-y-auto px-5 pb-1">
        <OpeningForm
          form={form}
          formId={formId}
          onSubmit={submit}
          disabled={pending}
        />
      </div>
      <DialogFooter className="-mx-5 -mb-5 p-4">
        <DialogClose render={<Button variant="outline" />}>
          Cancelar
        </DialogClose>
        <Button type="submit" form={formId} disabled={pending}>
          {pending && <Spinner data-icon="inline-start" />}
          {opening ? 'Salvar alterações' : 'Criar vaga'}
        </Button>
      </DialogFooter>
    </>
  );
}
