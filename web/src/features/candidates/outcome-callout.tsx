import {
  CircleCheckIcon,
  CircleSlashIcon,
  OctagonAlertIcon,
  UsersIcon,
} from 'lucide-react';
import type { ComponentType } from 'react';
import { ReloadHint } from '@/components/reload-hint';
import { OUTCOME_TONE, type Tone } from '@/components/tone-badge';
import { Alert, AlertDescription, AlertTitle } from '@/components/ui/alert';
import type { CandidateOutcome } from '@/lib/api-types';
import { OUTCOME_EXPLANATIONS, OUTCOME_LABELS } from '@/lib/labels';
import { cn } from '@/lib/utils';

const TONE_SURFACE: Record<Tone, string> = {
  neutral: 'border-border bg-neutral-soft text-neutral-tone',
  success: 'border-success/20 bg-success-soft text-success',
  warning: 'border-warning/20 bg-warning-soft text-warning',
  danger: 'border-destructive/20 bg-destructive-soft text-destructive',
  info: 'border-info/20 bg-info-soft text-info',
  violet: 'border-violet/20 bg-violet-soft text-violet',
  teal: 'border-teal/20 bg-teal-soft text-teal',
};

const ICON: Record<
  Exclude<CandidateOutcome, 'PROCESSING'>,
  ComponentType<{ className?: string }>
> = {
  EXTRACTION_FAILED: OctagonAlertIcon,
  ANALYSIS_FAILED: OctagonAlertIcon,
  NOT_ADVANCED: CircleSlashIcon,
  INTERVIEW_SCHEDULED: CircleCheckIcon,
  INTERVIEW_LIMIT_REACHED: UsersIcon,
};

/** What happened to this candidacy, in plain words. */
export function OutcomeCallout({
  outcome,
  onReload,
  reloading,
}: {
  outcome: CandidateOutcome;
  onReload: () => void;
  reloading: boolean;
}) {
  if (outcome === 'PROCESSING') {
    return (
      <ReloadHint
        title={OUTCOME_LABELS.PROCESSING}
        description={OUTCOME_EXPLANATIONS.PROCESSING}
        onReload={onReload}
        reloading={reloading}
      />
    );
  }
  const Icon = ICON[outcome];
  return (
    <Alert
      className={cn(
        'rounded-2xl px-4 py-3',
        TONE_SURFACE[OUTCOME_TONE[outcome]],
      )}
    >
      <Icon />
      <AlertTitle>{OUTCOME_LABELS[outcome]}</AlertTitle>
      <AlertDescription className="text-current/85">
        {OUTCOME_EXPLANATIONS[outcome]}
      </AlertDescription>
    </Alert>
  );
}
