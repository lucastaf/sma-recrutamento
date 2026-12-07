import { cn } from '@/lib/utils';
import { AgentAvatar } from './agent-avatar';
import type { AgentProgress } from './agents';

const CAPTION_TONE = {
  working: 'text-foreground',
  done: 'text-muted-foreground',
  failed: 'text-destructive',
  waiting: 'text-muted-foreground/70',
  skipped: 'text-muted-foreground/70',
} as const;

/**
 * The four agents in order, each with its face and one line on what it did for this candidacy.
 * The connector after an agent fills in once the next one has received the work.
 */
export function AgentPipeline({
  steps,
  className,
}: {
  steps: AgentProgress[];
  className?: string;
}) {
  return (
    <ol
      className={cn(
        'grid grid-cols-2 gap-x-3 gap-y-6 sm:grid-cols-4 sm:gap-x-0',
        className,
      )}
    >
      {steps.map((step, index) => {
        const last = index === steps.length - 1;
        // The line fills once the next agent has actually received the candidacy.
        const next = steps[index + 1]?.state;
        const passed =
          next === 'working' || next === 'done' || next === 'failed';
        return (
          <li
            key={step.agent.id}
            className="relative flex flex-col items-center gap-2 text-center"
            aria-current={step.state === 'working' ? 'step' : undefined}
            title={`${step.agent.summary} No JADE: ${step.agent.jadeName} (${step.agent.javaClass}).`}
          >
            {!last && (
              <span
                aria-hidden
                className="absolute top-8 left-[calc(50%+2.5rem)] hidden h-0.5 w-[calc(100%-5rem)] overflow-hidden rounded-full bg-border sm:block"
              >
                <span
                  className="block h-full origin-left rounded-full transition-transform duration-500 ease-out"
                  style={{
                    background: step.agent.color,
                    transform: `scaleX(${passed ? 1 : 0})`,
                  }}
                />
              </span>
            )}
            <span
              className={cn(
                'relative grid size-16 place-items-center rounded-3xl transition-colors',
                step.state === 'working' && 'bg-secondary',
              )}
            >
              <AgentAvatar id={step.agent.id} state={step.state} size="lg" />
            </span>
            <span className="flex flex-col gap-0.5">
              <span className="font-heading text-sm font-semibold">
                {step.agent.name}
              </span>
              <span className="text-xs text-muted-foreground">
                {step.agent.role}
              </span>
              <span className={cn('text-xs', CAPTION_TONE[step.state])}>
                {step.caption}
              </span>
            </span>
          </li>
        );
      })}
    </ol>
  );
}
