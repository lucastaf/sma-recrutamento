package br.edu.sma.behaviours.portal;

import br.edu.sma.agents.AbstractSmaAgent;
import br.edu.sma.behaviours.common.LogReportsBehaviour;
import br.edu.sma.communication.ConversationProtocol;

/** Sensor: recebe os resultados (INFORM / FAILURE) dos pedidos que o portal fez aos outros agentes. */
public class AgentFeedbackBehaviour extends LogReportsBehaviour {

    public AgentFeedbackBehaviour(AbstractSmaAgent agent) {
        super(agent, ConversationProtocol.RESUME_ANALYSIS, ConversationProtocol.INTERVIEW_SCHEDULING,
            ConversationProtocol.CANDIDATE_NOTIFICATION);
    }
}
