package br.edu.sma.agents;

import br.edu.sma.behaviours.analysis.AnalyzeResumeBehaviour;
import br.edu.sma.behaviours.common.LogReportsBehaviour;
import br.edu.sma.communication.ConversationProtocol;

/**
 * Agente de análise: calcula os três scores (textual, LLM, embeddings), persiste o resultado e decide, pela regra
 * {@code score final > score mínimo da vaga}, se a candidatura segue para o agendamento.
 */
public class ResumeAnalysisAgent extends AbstractSmaAgent {

    @Override
    protected AgentRole role() {
        return AgentRole.ANALISE;
    }

    @Override
    protected void configureBehaviours() {
        addThreadedBehaviour(new AnalyzeResumeBehaviour(this));
        addBehaviour(new LogReportsBehaviour(this, ConversationProtocol.INTERVIEW_SCHEDULING,
                ConversationProtocol.CANDIDATE_NOTIFICATION));
    }
}
