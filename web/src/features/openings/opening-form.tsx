import { zodResolver } from '@hookform/resolvers/zod';
import { PlusIcon, Trash2Icon } from 'lucide-react';
import { useId } from 'react';
import {
  Controller,
  type UseFormReturn,
  useFieldArray,
  useForm,
  useWatch,
} from 'react-hook-form';
import { Button } from '@/components/ui/button';
import {
  Field,
  FieldContent,
  FieldDescription,
  FieldError,
  FieldGroup,
  FieldLabel,
  FieldLegend,
  FieldSet,
} from '@/components/ui/field';
import { Input } from '@/components/ui/input';
import { Switch } from '@/components/ui/switch';
import { Textarea } from '@/components/ui/textarea';
import { cn } from '@/lib/utils';
import { type OpeningFormValues, openingFormSchema } from './opening-schema';

export function useOpeningForm(defaultValues: OpeningFormValues) {
  return useForm<OpeningFormValues>({
    resolver: zodResolver(openingFormSchema),
    defaultValues,
    mode: 'onTouched',
  });
}

/** Opening fields: data, rules and the weighted requisites. Submit lives in the dialog footer. */
export function OpeningForm({
  form,
  formId,
  onSubmit,
  disabled,
}: {
  form: UseFormReturn<OpeningFormValues>;
  formId: string;
  onSubmit: (values: OpeningFormValues) => void;
  disabled?: boolean;
}) {
  const id = useId();
  const {
    register,
    control,
    handleSubmit,
    formState: { errors },
  } = form;

  return (
    <form
      id={formId}
      noValidate
      onSubmit={handleSubmit(onSubmit)}
      className="flex flex-col gap-6"
    >
      <fieldset disabled={disabled} className="contents">
        <FieldGroup>
          <Field data-invalid={Boolean(errors.title)}>
            <FieldLabel htmlFor={`${id}-title`}>Título</FieldLabel>
            <Input
              id={`${id}-title`}
              placeholder="Ex.: Desenvolvedora back-end Java"
              autoComplete="off"
              aria-invalid={Boolean(errors.title)}
              {...register('title')}
            />
            <FieldError errors={[errors.title]} />
          </Field>

          <Field data-invalid={Boolean(errors.description)}>
            <FieldLabel htmlFor={`${id}-description`}>Descrição</FieldLabel>
            <Textarea
              id={`${id}-description`}
              rows={4}
              className="max-h-60"
              placeholder="Responsabilidades, contexto do time e o que se espera de quem entrar."
              aria-invalid={Boolean(errors.description)}
              {...register('description')}
            />
            <FieldDescription>
              O LLM e os embeddings comparam o currículo com este texto.
            </FieldDescription>
            <FieldError errors={[errors.description]} />
          </Field>

          <div className="grid gap-5 sm:grid-cols-2">
            <Field data-invalid={Boolean(errors.minScore)}>
              <FieldLabel htmlFor={`${id}-min`}>Score mínimo</FieldLabel>
              <Input
                id={`${id}-min`}
                type="number"
                inputMode="numeric"
                min={0}
                max={100}
                step={1}
                aria-invalid={Boolean(errors.minScore)}
                {...register('minScore', { valueAsNumber: true })}
              />
              <FieldDescription>
                De 0 a 100. Só avança quem ficar acima dele.
              </FieldDescription>
              <FieldError errors={[errors.minScore]} />
            </Field>
            <Field data-invalid={Boolean(errors.maxInterviews)}>
              <FieldLabel htmlFor={`${id}-max`}>
                Limite de entrevistas
              </FieldLabel>
              <Input
                id={`${id}-max`}
                type="number"
                inputMode="numeric"
                min={1}
                step={1}
                aria-invalid={Boolean(errors.maxInterviews)}
                {...register('maxInterviews', { valueAsNumber: true })}
              />
              <FieldDescription>
                Realizadas ou não, todas contam.
              </FieldDescription>
              <FieldError errors={[errors.maxInterviews]} />
            </Field>
          </div>

          <Controller
            control={control}
            name="open"
            render={({ field }) => (
              <Field orientation="horizontal" className="rounded-xl border p-3">
                <FieldContent>
                  <FieldLabel htmlFor={`${id}-open`}>Vaga aberta</FieldLabel>
                  <FieldDescription>
                    Vagas fechadas não recebem novos currículos.
                  </FieldDescription>
                </FieldContent>
                <Switch
                  id={`${id}-open`}
                  checked={field.value}
                  onCheckedChange={(checked) => field.onChange(checked)}
                  onBlur={field.onBlur}
                  disabled={disabled}
                />
              </Field>
            )}
          />
        </FieldGroup>

        <RequisitesFields form={form} idPrefix={id} />
      </fieldset>
    </form>
  );
}

function RequisitesFields({
  form,
  idPrefix,
}: {
  form: UseFormReturn<OpeningFormValues>;
  idPrefix: string;
}) {
  const {
    control,
    register,
    formState: { errors },
  } = form;
  const { fields, append, remove } = useFieldArray({
    control,
    name: 'requisites',
  });
  const weights = useWatch({ control, name: 'requisites' }) ?? [];
  const sum = weights.reduce(
    (acc, r) => acc + (Number.isFinite(r?.weight) ? r.weight : 0),
    0,
  );
  const listError = errors.requisites?.root ?? errors.requisites;
  const listMessage =
    listError && 'message' in listError ? listError.message : undefined;

  return (
    <FieldSet>
      <FieldLegend>Requisitos</FieldLegend>
      <FieldDescription>
        Cada requisito é procurado no texto do currículo. O peso, de 0 a 100,
        define quanto ele vale no score textual.
      </FieldDescription>

      <ul className="flex flex-col gap-2">
        {fields.map((item, index) => {
          const rowErrors = errors.requisites?.[index];
          const weight = weights[index]?.weight;
          const share =
            sum > 0 && Number.isFinite(weight)
              ? Math.round((weight / sum) * 100)
              : 0;
          return (
            <li key={item.id} className="flex flex-col gap-1">
              <div className="flex items-start gap-2">
                <Field
                  className="flex-1"
                  data-invalid={Boolean(rowErrors?.text)}
                >
                  <FieldLabel
                    htmlFor={`${idPrefix}-req-${index}`}
                    className="sr-only"
                  >
                    Requisito {index + 1}
                  </FieldLabel>
                  <Input
                    id={`${idPrefix}-req-${index}`}
                    placeholder="Ex.: Spring Boot"
                    autoComplete="off"
                    aria-invalid={Boolean(rowErrors?.text)}
                    {...register(`requisites.${index}.text`)}
                  />
                </Field>
                <Field
                  className="w-24 shrink-0"
                  data-invalid={Boolean(rowErrors?.weight)}
                >
                  <FieldLabel
                    htmlFor={`${idPrefix}-weight-${index}`}
                    className="sr-only"
                  >
                    Peso do requisito {index + 1}
                  </FieldLabel>
                  <Input
                    id={`${idPrefix}-weight-${index}`}
                    type="number"
                    inputMode="numeric"
                    min={0}
                    max={100}
                    step={1}
                    className="text-right tabular-nums"
                    aria-invalid={Boolean(rowErrors?.weight)}
                    {...register(`requisites.${index}.weight`, {
                      valueAsNumber: true,
                    })}
                  />
                </Field>
                <span
                  className="mt-1.5 w-10 shrink-0 text-right text-xs text-muted-foreground tabular-nums"
                  title="Parte do total de pesos"
                >
                  {share}%
                </span>
                <Button
                  type="button"
                  variant="ghost"
                  size="icon"
                  aria-label={`Remover requisito ${index + 1}`}
                  disabled={fields.length === 1}
                  onClick={() => remove(index)}
                  className="text-muted-foreground hover:text-destructive"
                >
                  <Trash2Icon />
                </Button>
              </div>
              <FieldError
                className="text-xs"
                errors={[rowErrors?.text, rowErrors?.weight].filter(Boolean)}
              />
            </li>
          );
        })}
      </ul>

      <div className="flex flex-wrap items-center justify-between gap-3">
        <Button
          type="button"
          variant="outline"
          size="sm"
          onClick={() => append({ text: '', weight: 10 })}
        >
          <PlusIcon data-icon="inline-start" />
          Adicionar requisito
        </Button>
        <p
          className={cn(
            'text-sm tabular-nums',
            sum > 0 ? 'text-muted-foreground' : 'text-destructive',
          )}
          aria-live="polite"
        >
          Soma dos pesos: <strong className="font-semibold">{sum}</strong>
        </p>
      </div>
      {listMessage && <FieldError>{listMessage}</FieldError>}
    </FieldSet>
  );
}
