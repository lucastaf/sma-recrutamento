import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import type { CandidateDetail } from '@/lib/api-types';
import { AgentPipeline } from '../agents/agent-pipeline';
import { agentProgress, currentAgent } from '../agents/agents';

/** Who handled this candidacy and, while it runs, who has it right now. Refreshes on its own. */
export function AgentsCard({ candidate }: { candidate: CandidateDetail }) {
  const approved = candidate.analysis
    ? candidate.analysis.finalScore > candidate.analysis.minScore
    : undefined;
  const steps = agentProgress(candidate.stage, candidate.outcome, approved);
  const holder = currentAgent(candidate.stage);
  return (
    <Card className="rounded-2xl">
      <CardHeader className="flex flex-row items-baseline justify-between gap-4">
        <CardTitle aria-live="polite">
          {holder
            ? `${holder.name} está ${holder.doing}`
            : 'Os agentes que cuidaram desta candidatura'}
        </CardTitle>
      </CardHeader>
      <CardContent>
        <AgentPipeline steps={steps} />
      </CardContent>
    </Card>
  );
}
