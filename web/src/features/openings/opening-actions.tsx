import { useNavigate } from '@tanstack/react-router';
import { LockIcon, LockOpenIcon, PencilIcon, Trash2Icon } from 'lucide-react';
import { useState } from 'react';
import { toast } from 'sonner';
import {
  AlertDialog,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
} from '@/components/ui/alert-dialog';
import { Button } from '@/components/ui/button';
import { Spinner } from '@/components/ui/spinner';
import { errorMessage } from '@/lib/api-client';
import type { OpeningDetail } from '@/lib/api-types';
import { OpeningFormDialog } from './opening-form-dialog';
import { useDeleteOpening, useSetOpeningStatus } from './queries';

export function OpeningActions({ opening }: { opening: OpeningDetail }) {
  const [editing, setEditing] = useState(false);
  const [confirmingDelete, setConfirmingDelete] = useState(false);
  const setStatus = useSetOpeningStatus(opening.id);

  const toggleStatus = () =>
    setStatus.mutate(!opening.open, {
      onSuccess: (updated) =>
        toast.success(updated.open ? 'Vaga aberta' : 'Vaga fechada', {
          description: updated.open
            ? 'Ela volta a receber currículos.'
            : 'Novos currículos ficam bloqueados.',
        }),
      onError: (error) =>
        toast.error(errorMessage(error, 'Não foi possível mudar o status.')),
    });

  return (
    <>
      <Button variant="outline" onClick={() => setEditing(true)}>
        <PencilIcon data-icon="inline-start" />
        Editar
      </Button>
      <Button
        variant="outline"
        onClick={toggleStatus}
        disabled={setStatus.isPending}
      >
        {setStatus.isPending ? (
          <Spinner data-icon="inline-start" />
        ) : opening.open ? (
          <LockIcon data-icon="inline-start" />
        ) : (
          <LockOpenIcon data-icon="inline-start" />
        )}
        {opening.open ? 'Fechar vaga' : 'Abrir vaga'}
      </Button>
      <Button variant="destructive" onClick={() => setConfirmingDelete(true)}>
        <Trash2Icon data-icon="inline-start" />
        Excluir
      </Button>

      <OpeningFormDialog
        open={editing}
        onOpenChange={setEditing}
        opening={opening}
      />
      <DeleteOpeningDialog
        opening={opening}
        open={confirmingDelete}
        onOpenChange={setConfirmingDelete}
      />
    </>
  );
}

function DeleteOpeningDialog({
  opening,
  open,
  onOpenChange,
}: {
  opening: OpeningDetail;
  open: boolean;
  onOpenChange: (open: boolean) => void;
}) {
  const navigate = useNavigate();
  const remove = useDeleteOpening(opening.id);
  const hasCandidates = opening.candidateCount > 0;

  const confirm = () =>
    remove.mutate(undefined, {
      onSuccess: () => {
        toast.success('Vaga excluída');
        onOpenChange(false);
        void navigate({ to: '/vagas' });
      },
      onError: (error) => {
        toast.error(errorMessage(error, 'Não foi possível excluir a vaga.'));
        onOpenChange(false);
      },
    });

  return (
    <AlertDialog open={open} onOpenChange={onOpenChange}>
      <AlertDialogContent>
        <AlertDialogHeader>
          <AlertDialogTitle>Excluir “{opening.title}”?</AlertDialogTitle>
          <AlertDialogDescription>
            {hasCandidates
              ? 'Esta vaga já tem candidaturas, então a API deve recusar a exclusão. Feche a vaga se quiser parar de receber currículos.'
              : 'A vaga e seus requisitos saem do sistema. Não dá para desfazer.'}
          </AlertDialogDescription>
        </AlertDialogHeader>
        <AlertDialogFooter>
          <AlertDialogCancel>Cancelar</AlertDialogCancel>
          <Button
            variant="destructive"
            onClick={confirm}
            disabled={remove.isPending}
          >
            {remove.isPending && <Spinner data-icon="inline-start" />}
            Excluir vaga
          </Button>
        </AlertDialogFooter>
      </AlertDialogContent>
    </AlertDialog>
  );
}
