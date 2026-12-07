import { Link } from '@tanstack/react-router';
import { CalendarClockIcon, CalendarDaysIcon } from 'lucide-react';
import { InterviewDoneBadge } from '@/components/tone-badge';
import { buttonVariants } from '@/components/ui/button';
import {
  Card,
  CardContent,
  CardDescription,
  CardFooter,
  CardHeader,
  CardTitle,
} from '@/components/ui/card';
import type { CandidateOutcome, InterviewSlot } from '@/lib/api-types';
import { formatLongDate, formatTimeRange } from '@/lib/format';

export function InterviewCard({
  interview,
  outcome,
}: {
  interview: InterviewSlot | null | undefined;
  outcome: CandidateOutcome;
}) {
  if (!interview) {
    return (
      <Card className="rounded-2xl">
        <CardHeader>
          <CardTitle className="flex items-center gap-2 font-heading text-base">
            <CalendarDaysIcon
              aria-hidden
              className="size-4 text-muted-foreground"
            />
            Entrevista
          </CardTitle>
          <CardDescription>{noInterviewReason(outcome)}</CardDescription>
        </CardHeader>
      </Card>
    );
  }

  return (
    <Card className="rounded-2xl">
      <CardHeader>
        <CardTitle className="flex items-center gap-2 font-heading text-base">
          <CalendarClockIcon aria-hidden className="size-4 text-primary" />
          Entrevista
        </CardTitle>
      </CardHeader>
      <CardContent className="flex flex-col gap-3">
        <div className="flex flex-col">
          <span className="font-heading text-3xl font-semibold tabular-nums">
            {formatTimeRange(interview.scheduledAt, interview.endsAt)}
          </span>
          <span className="text-sm text-muted-foreground">
            {formatLongDate(interview.scheduledAt)} (GMT-3)
          </span>
        </div>
        <InterviewDoneBadge done={interview.done} />
      </CardContent>
      <CardFooter>
        <Link
          to="/agenda"
          hash={`entrevista-${interview.id}`}
          className={buttonVariants({
            variant: 'outline',
            className: 'w-full',
          })}
        >
          Ver na agenda
        </Link>
      </CardFooter>
    </Card>
  );
}

function noInterviewReason(outcome: CandidateOutcome): string {
  switch (outcome) {
    case 'PROCESSING':
      return 'Ainda não decidido. A entrevista só é marcada depois da análise.';
    case 'NOT_ADVANCED':
      return 'Sem entrevista: o score final não passou do mínimo.';
    case 'INTERVIEW_LIMIT_REACHED':
      return 'Sem entrevista: a vaga já tinha atingido o limite.';
    case 'EXTRACTION_FAILED':
    case 'ANALYSIS_FAILED':
      return 'Sem entrevista: o processo parou antes da análise terminar.';
    default:
      return 'Nenhuma entrevista registrada.';
  }
}
