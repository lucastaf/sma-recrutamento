import { z } from 'zod';

/**
 * Zod mirrors of the schemas in api/openapi.yaml. Every response is parsed with them,
 * so a contract drift shows up as a clear error instead of a broken screen.
 * Datetimes stay as ISO strings (offset -03:00) and are formatted in `format.ts`.
 */

export const Problem = z.object({
  type: z.string().optional(),
  title: z.string().optional(),
  status: z.number().optional(),
  detail: z.string().optional(),
  errors: z.record(z.string(), z.string()).optional(),
});
export type Problem = z.infer<typeof Problem>;

export const RequisiteInput = z.object({
  text: z.string(),
  weight: z.number().int(),
});
export type RequisiteInput = z.infer<typeof RequisiteInput>;

export const Requisite = RequisiteInput.extend({ id: z.number().int() });
export type Requisite = z.infer<typeof Requisite>;

export const OpeningInput = z.object({
  title: z.string(),
  description: z.string(),
  open: z.boolean(),
  minScore: z.number().int(),
  maxInterviews: z.number().int(),
  requisites: z.array(RequisiteInput),
});
export type OpeningInput = z.infer<typeof OpeningInput>;

export const OpeningSummary = z.object({
  id: z.number().int(),
  title: z.string(),
  open: z.boolean(),
  minScore: z.number().int(),
  maxInterviews: z.number().int(),
  candidateCount: z.number().int(),
  interviewCount: z.number().int(),
  createdAt: z.string(),
});
export type OpeningSummary = z.infer<typeof OpeningSummary>;

export const OpeningDetail = OpeningSummary.extend({
  description: z.string(),
  requisites: z.array(Requisite),
});
export type OpeningDetail = z.infer<typeof OpeningDetail>;

export const CandidateStatus = z.enum(['EM_ANDAMENTO', 'CONCLUIDO']);
export type CandidateStatus = z.infer<typeof CandidateStatus>;

export const CandidateOutcome = z.enum([
  'PROCESSING',
  'EXTRACTION_FAILED',
  'ANALYSIS_FAILED',
  'NOT_ADVANCED',
  'INTERVIEW_SCHEDULED',
  'INTERVIEW_LIMIT_REACHED',
]);
export type CandidateOutcome = z.infer<typeof CandidateOutcome>;

/** Agent currently holding the candidacy, derived by the API; DONE once concluded. */
export const CandidateStage = z.enum([
  'EXTRACTION',
  'ANALYSIS',
  'SCHEDULING',
  'COMMUNICATION',
  'DONE',
]);
export type CandidateStage = z.infer<typeof CandidateStage>;

export const CandidateSummary = z.object({
  id: z.number().int(),
  name: z.string(),
  email: z.string(),
  status: CandidateStatus,
  outcome: CandidateOutcome,
  stage: CandidateStage,
  appliedAt: z.string(),
  finalScore: z.number().nullish(),
});
export type CandidateSummary = z.infer<typeof CandidateSummary>;

export const Analysis = z.object({
  textScore: z.number(),
  llmScore: z.number(),
  embeddingScore: z.number(),
  finalScore: z.number(),
  minScore: z.number().int(),
  llmRationale: z.string().nullish(),
  matchedRequisites: z.array(z.string()).optional().default([]),
  analyzedAt: z.string(),
});
export type Analysis = z.infer<typeof Analysis>;

export const InterviewSlot = z.object({
  id: z.number().int(),
  scheduledAt: z.string(),
  endsAt: z.string(),
  done: z.boolean(),
});
export type InterviewSlot = z.infer<typeof InterviewSlot>;

export const NotificationType = z.enum([
  'EXTRACTION_FAILED',
  'ANALYSIS_FAILED',
  'NOT_ADVANCED',
  'INVITED',
  'INTERVIEW_SCHEDULED',
  'INTERVIEW_LIMIT_REACHED',
]);
export type NotificationType = z.infer<typeof NotificationType>;

export const Notification = z.object({
  id: z.number().int(),
  type: NotificationType,
  recipient: z.string(),
  subject: z.string(),
  content: z.string(),
  sentAt: z.string(),
  error: z.string().nullish(),
});
export type Notification = z.infer<typeof Notification>;

export const CandidateDetail = CandidateSummary.extend({
  opening: z.object({
    id: z.number().int(),
    title: z.string(),
    minScore: z.number().int(),
  }),
  resumeText: z.string().nullish(),
  analysis: Analysis.nullish(),
  interview: InterviewSlot.nullish(),
  notifications: z.array(Notification),
});
export type CandidateDetail = z.infer<typeof CandidateDetail>;

export const Interview = InterviewSlot.extend({
  candidate: z.object({
    id: z.number().int(),
    name: z.string(),
    email: z.string(),
  }),
  opening: z.object({
    id: z.number().int(),
    title: z.string(),
  }),
});
export type Interview = z.infer<typeof Interview>;
