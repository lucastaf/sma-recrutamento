import { z } from 'zod';
import type { OpeningDetail, OpeningInput } from '@/lib/api-types';

const integer = (label: string) =>
  z
    .number({ error: `Informe ${label}.` })
    .int({ error: 'Use um número inteiro.' });

/** Form rules mirror the API: weights 0–100, at least one requisite, and a positive sum. */
export const openingFormSchema = z
  .object({
    title: z
      .string()
      .trim()
      .min(1, { error: 'Dê um título para a vaga.' })
      .max(255, { error: 'Use até 255 caracteres.' }),
    description: z
      .string()
      .trim()
      .min(1, { error: 'Descreva a vaga: ela também orienta a análise.' }),
    minScore: integer('o score mínimo')
      .min(0, { error: 'O score mínimo vai de 0 a 100.' })
      .max(100, { error: 'O score mínimo vai de 0 a 100.' }),
    maxInterviews: integer('o limite de entrevistas').min(1, {
      error: 'Permita pelo menos 1 entrevista.',
    }),
    open: z.boolean(),
    requisites: z
      .array(
        z.object({
          text: z
            .string()
            .trim()
            .min(1, { error: 'Escreva o requisito.' })
            .max(255, { error: 'Use até 255 caracteres.' }),
          weight: integer('o peso')
            .min(0, { error: 'Peso de 0 a 100.' })
            .max(100, { error: 'Peso de 0 a 100.' }),
        }),
      )
      .min(1, { error: 'Adicione pelo menos um requisito.' }),
  })
  .superRefine((value, ctx) => {
    const sum = value.requisites.reduce(
      (acc, r) => acc + (Number.isFinite(r.weight) ? r.weight : 0),
      0,
    );
    if (value.requisites.length > 0 && sum <= 0) {
      ctx.addIssue({
        code: 'custom',
        path: ['requisites'],
        message: 'A soma dos pesos precisa ser maior que zero.',
      });
    }
  });

export type OpeningFormValues = z.infer<typeof openingFormSchema>;

export const emptyOpening: OpeningFormValues = {
  title: '',
  description: '',
  minScore: 70,
  maxInterviews: 5,
  open: true,
  requisites: [{ text: '', weight: 50 }],
};

export function toFormValues(opening: OpeningDetail): OpeningFormValues {
  return {
    title: opening.title,
    description: opening.description,
    minScore: opening.minScore,
    maxInterviews: opening.maxInterviews,
    open: opening.open,
    requisites: opening.requisites.map(({ text, weight }) => ({
      text,
      weight,
    })),
  };
}

export const toOpeningInput = (values: OpeningFormValues): OpeningInput =>
  values;

export const OPENING_FIELDS = [
  'title',
  'description',
  'minScore',
  'maxInterviews',
  'open',
  'requisites',
] as const;
