import type { ComponentProps } from 'react';
import { Badge } from '@/components/ui/badge';
import type { CandidateOutcome, CandidateStatus } from '@/lib/api-types';
import { CANDIDATE_STATUS_LABELS, OUTCOME_LABELS } from '@/lib/labels';
import { cn } from '@/lib/utils';

export type Tone =
  | 'neutral'
  | 'success'
  | 'warning'
  | 'danger'
  | 'info'
  | 'violet'
  | 'teal';

const TONE_CLASS: Record<Tone, string> = {
  neutral: 'bg-neutral-soft text-neutral-tone',
  success: 'bg-success-soft text-success',
  warning: 'bg-warning-soft text-warning',
  danger: 'bg-destructive-soft text-destructive',
  info: 'bg-info-soft text-info',
  violet: 'bg-violet-soft text-violet',
  teal: 'bg-teal-soft text-teal',
};

/** Soft-filled badge: strong text on a pale fill of the same hue. */
export function ToneBadge({
  tone,
  className,
  ...props
}: ComponentProps<typeof Badge> & { tone: Tone }) {
  return (
    <Badge
      variant="secondary"
      className={cn(TONE_CLASS[tone], className)}
      {...props}
    />
  );
}

/** Small dot that pulses while something is still running. */
function LiveDot() {
  return (
    <span
      className="size-1.5 rounded-full bg-current motion-safe:animate-pulse"
      aria-hidden
    />
  );
}

export function OpeningStatusBadge({ open }: { open: boolean }) {
  return (
    <ToneBadge tone={open ? 'success' : 'neutral'}>
      {open ? 'Aberta' : 'Fechada'}
    </ToneBadge>
  );
}

export function CandidateStatusBadge({ status }: { status: CandidateStatus }) {
  return (
    <ToneBadge tone={status === 'EM_ANDAMENTO' ? 'info' : 'neutral'}>
      {status === 'EM_ANDAMENTO' && <LiveDot />}
      {CANDIDATE_STATUS_LABELS[status]}
    </ToneBadge>
  );
}

export const OUTCOME_TONE: Record<CandidateOutcome, Tone> = {
  PROCESSING: 'info',
  EXTRACTION_FAILED: 'danger',
  ANALYSIS_FAILED: 'danger',
  NOT_ADVANCED: 'warning',
  INTERVIEW_SCHEDULED: 'success',
  INTERVIEW_LIMIT_REACHED: 'violet',
};

export function OutcomeBadge({ outcome }: { outcome: CandidateOutcome }) {
  return (
    <ToneBadge tone={OUTCOME_TONE[outcome]}>
      {outcome === 'PROCESSING' && <LiveDot />}
      {OUTCOME_LABELS[outcome]}
    </ToneBadge>
  );
}

export function InterviewDoneBadge({ done }: { done: boolean }) {
  return (
    <ToneBadge tone={done ? 'success' : 'neutral'}>
      {done ? 'Realizada' : 'Não realizada'}
    </ToneBadge>
  );
}
