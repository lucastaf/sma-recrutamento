package br.edu.sma.agents.analysis;

import br.edu.sma.agents.AgentArguments;
import br.edu.sma.analysis.AnalysisService;
import jade.core.Agent;

/**
 * Agente de análise: calcula os scores textual, LLM e de embeddings; se o score final supera o mínimo da
 * vaga pede uma entrevista ao agente de agendamento, senão encerra o processo via comunicação.
 */
public class ResumeAnalysisAgent extends Agent {
    @Override
    protected void setup() {
        AnalysisService analysis = AgentArguments.require(this, AnalysisService.class);
        addBehaviour(new AnalyzeResumeBehaviour(this, analysis));
        addBehaviour(new ReceiveSchedulingReplyBehaviour(this));
    }
}
