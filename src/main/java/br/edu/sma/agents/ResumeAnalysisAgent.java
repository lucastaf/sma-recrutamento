package br.edu.sma.agents;

import br.edu.sma.behaviours.common.LogReportsBehaviour;
import br.edu.sma.behaviours.resume.AnalyzeResumeBehaviour;
import br.edu.sma.communication.ConversationProtocol;

/**
 * Agente de análise de currículos: compara currículos com os requisitos da vaga e registra
 * a compatibilidade para revisão do RH (apoio à decisão).
 */
public class ResumeAnalysisAgent extends AbstractSmaAgent {

    @Override
    protected AgentRole role() {
        return AgentRole.ANALISE;
    }

    @Override
    protected void configureBehaviours() {
        // A chamada à LLM pode levar segundos: roda em thread dedicada.
        addThreadedBehaviour(new AnalyzeResumeBehaviour(this));
        addBehaviour(new LogReportsBehaviour(this, ConversationProtocol.CANDIDATE_NOTIFICATION));
    }
}
