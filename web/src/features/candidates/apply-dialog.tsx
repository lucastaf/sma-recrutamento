import { zodResolver } from '@hookform/resolvers/zod';
import { FileTextIcon, FileUpIcon, XIcon } from 'lucide-react';
import { type DragEvent, useId, useState } from 'react';
import { Controller, useForm } from 'react-hook-form';
import { toast } from 'sonner';
import { z } from 'zod';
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
import {
  Field,
  FieldDescription,
  FieldError,
  FieldGroup,
  FieldLabel,
} from '@/components/ui/field';
import { Input } from '@/components/ui/input';
import {
  Progress,
  ProgressLabel,
  ProgressValue,
} from '@/components/ui/progress';
import { Spinner } from '@/components/ui/spinner';
import { ApiError, errorMessage } from '@/lib/api-client';
import { applyFieldErrors } from '@/lib/form-errors';
import { formatBytes } from '@/lib/format';
import { cn } from '@/lib/utils';
import { useApply } from './queries';

const MAX_BYTES = 2 * 1024 * 1024;

const isPdf = (file: File) =>
  file.type === 'application/pdf' || file.name.toLowerCase().endsWith('.pdf');

const applySchema = z.object({
  name: z
    .string()
    .trim()
    .min(1, { error: 'Informe o nome do candidato.' })
    .max(255, { error: 'Use até 255 caracteres.' }),
  email: z
    .email({ error: 'Informe um email válido.' })
    .max(255, { error: 'Use até 255 caracteres.' }),
  file: z
    .instanceof(File, { error: 'Escolha o PDF do currículo.' })
    .refine(isPdf, { error: 'O arquivo precisa ser um PDF.' })
    .refine((file) => file.size <= MAX_BYTES, {
      error: 'O PDF passa de 2 MB. Envie um arquivo menor.',
    }),
});
type ApplyValues = z.infer<typeof applySchema>;

const APPLY_FIELDS = ['name', 'email', 'file'] as const;

export function ApplyDialog({
  openingId,
  openingTitle,
  open,
  onOpenChange,
}: {
  openingId: number;
  openingTitle: string;
  open: boolean;
  onOpenChange: (open: boolean) => void;
}) {
  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="gap-5 p-5 sm:max-w-lg">
        <ApplyForm
          openingId={openingId}
          openingTitle={openingTitle}
          onDone={() => onOpenChange(false)}
        />
      </DialogContent>
    </Dialog>
  );
}

function ApplyForm({
  openingId,
  openingTitle,
  onDone,
}: {
  openingId: number;
  openingTitle: string;
  onDone: () => void;
}) {
  const id = useId();
  const apply = useApply(openingId);
  const [progress, setProgress] = useState(0);
  const form = useForm<ApplyValues>({
    resolver: zodResolver(applySchema),
    defaultValues: { name: '', email: '' },
    mode: 'onTouched',
  });
  const {
    register,
    control,
    handleSubmit,
    setError,
    formState: { errors },
  } = form;

  const submit = (values: ApplyValues) => {
    setProgress(0);
    apply.mutate(
      { ...values, onProgress: setProgress },
      {
        onSuccess: (candidate) => {
          toast.success('Currículo enviado', {
            description: `${candidate.name} entrou na fila de análise. Recarregue a página mais tarde para ver o resultado.`,
          });
          onDone();
        },
        onError: (error) => {
          applyFieldErrors(error, setError, APPLY_FIELDS);
          if (
            error instanceof ApiError &&
            (error.status === 413 || error.status === 415)
          ) {
            setError('file', { type: 'server', message: error.detail });
          }
          toast.error(
            errorMessage(error, 'Não foi possível enviar o currículo.'),
          );
        },
      },
    );
  };

  const pending = apply.isPending;

  return (
    <>
      <DialogHeader>
        <DialogTitle className="text-lg font-semibold">
          Enviar currículo
        </DialogTitle>
        <DialogDescription>
          Para a vaga “{openingTitle}”. Depois do envio, os agentes leem o PDF,
          calculam os scores e marcam a entrevista se o candidato passar do
          mínimo.
        </DialogDescription>
      </DialogHeader>

      <form id={`${id}-form`} noValidate onSubmit={handleSubmit(submit)}>
        <fieldset disabled={pending} className="contents">
          <FieldGroup>
            <Field data-invalid={Boolean(errors.name)}>
              <FieldLabel htmlFor={`${id}-name`}>Nome</FieldLabel>
              <Input
                id={`${id}-name`}
                autoComplete="name"
                aria-invalid={Boolean(errors.name)}
                {...register('name')}
              />
              <FieldError errors={[errors.name]} />
            </Field>
            <Field data-invalid={Boolean(errors.email)}>
              <FieldLabel htmlFor={`${id}-email`}>Email</FieldLabel>
              <Input
                id={`${id}-email`}
                type="email"
                autoComplete="email"
                placeholder="nome@exemplo.com"
                aria-invalid={Boolean(errors.email)}
                {...register('email')}
              />
              <FieldDescription>
                As notificações do processo vão para este endereço.
              </FieldDescription>
              <FieldError errors={[errors.email]} />
            </Field>
            <Controller
              control={control}
              name="file"
              render={({ field, fieldState }) => (
                <Field data-invalid={Boolean(fieldState.error)}>
                  <FieldLabel htmlFor={`${id}-file`}>
                    Currículo em PDF
                  </FieldLabel>
                  <PdfDropzone
                    inputId={`${id}-file`}
                    file={field.value}
                    invalid={Boolean(fieldState.error)}
                    disabled={pending}
                    onChange={(file) => {
                      field.onChange(file);
                      field.onBlur();
                    }}
                  />
                  <FieldError errors={[fieldState.error]} />
                </Field>
              )}
            />
          </FieldGroup>
        </fieldset>
      </form>

      {pending && (
        <Progress value={Math.round(progress * 100)}>
          <ProgressLabel>
            {progress < 1 ? 'Enviando o PDF' : 'Aguardando a API'}
          </ProgressLabel>
          <ProgressValue />
        </Progress>
      )}

      <DialogFooter className="-mx-5 -mb-5 p-4">
        <DialogClose render={<Button variant="outline" />}>
          Cancelar
        </DialogClose>
        <Button type="submit" form={`${id}-form`} disabled={pending}>
          {pending && <Spinner data-icon="inline-start" />}
          Enviar currículo
        </Button>
      </DialogFooter>
    </>
  );
}

/** Drop area that is also a label for the hidden file input, so click, keyboard and drag all work. */
function PdfDropzone({
  inputId,
  file,
  invalid,
  disabled,
  onChange,
}: {
  inputId: string;
  file: File | undefined;
  invalid: boolean;
  disabled: boolean;
  onChange: (file: File | undefined) => void;
}) {
  const [dragging, setDragging] = useState(false);

  const onDrop = (event: DragEvent) => {
    event.preventDefault();
    setDragging(false);
    if (disabled) return;
    const dropped = event.dataTransfer.files[0];
    if (dropped) onChange(dropped);
  };

  if (file) {
    const tooBig = file.size > MAX_BYTES;
    return (
      <div
        className={cn(
          'flex items-center gap-3 rounded-xl border bg-muted/40 p-3',
          invalid && 'border-destructive/60',
        )}
      >
        <span className="flex size-10 shrink-0 items-center justify-center rounded-lg bg-secondary text-secondary-foreground">
          <FileTextIcon aria-hidden className="size-5" />
        </span>
        <span className="flex min-w-0 flex-1 flex-col">
          <span className="truncate text-sm font-medium" title={file.name}>
            {file.name}
          </span>
          <span
            className={cn(
              'text-xs tabular-nums',
              tooBig ? 'text-destructive' : 'text-muted-foreground',
            )}
          >
            {formatBytes(file.size)} de no máximo 2 MB
          </span>
        </span>
        <Button
          type="button"
          variant="ghost"
          size="icon"
          aria-label="Remover arquivo"
          disabled={disabled}
          onClick={() => onChange(undefined)}
        >
          <XIcon />
        </Button>
      </div>
    );
  }

  return (
    <label
      htmlFor={inputId}
      onDragOver={(event) => {
        event.preventDefault();
        setDragging(true);
      }}
      onDragLeave={() => setDragging(false)}
      onDrop={onDrop}
      className={cn(
        'flex cursor-pointer flex-col items-center gap-2 rounded-xl border border-dashed border-input px-4 py-7 text-center transition-colors hover:border-primary/60 hover:bg-secondary/40 has-focus-visible:border-ring has-focus-visible:ring-3 has-focus-visible:ring-ring/50',
        dragging && 'border-primary bg-secondary/50',
        invalid && 'border-destructive/60',
      )}
    >
      <FileUpIcon aria-hidden className="size-6 text-primary" />
      <span className="text-sm font-medium">
        Arraste o PDF aqui ou clique para escolher
      </span>
      <span className="text-xs text-muted-foreground">
        Somente PDF, até 2 MB
      </span>
      <input
        id={inputId}
        type="file"
        accept="application/pdf,.pdf"
        className="sr-only"
        disabled={disabled}
        aria-invalid={invalid}
        onChange={(event) => {
          onChange(event.target.files?.[0]);
          event.target.value = '';
        }}
      />
    </label>
  );
}
