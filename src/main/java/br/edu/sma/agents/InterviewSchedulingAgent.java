package br.edu.sma.agents;

import br.edu.sma.behaviours.common.LogReportsBehaviour;
import br.edu.sma.behaviours.scheduling.HandleCandidateReplyBehaviour;
import br.edu.sma.behaviours.scheduling.ScheduleInterviewBehaviour;
import br.edu.sma.communication.ConversationProtocol;

/**
 * Agente de agendamento: encontra horários livres, propõe ao candidato, confirma, reagenda e cancela.
 */
public class InterviewSchedulingAgent extends AbstractSmaAgent {

    @Override
    protected AgentRole role() {
        return AgentRole.AGENDAMENTO;
    }

    @Override
    protected void configureBehaviours() {
        addBehaviour(new ScheduleInterviewBehaviour(this));
        addBehaviour(new HandleCandidateReplyBehaviour(this));
        addBehaviour(new LogReportsBehaviour(this, ConversationProtocol.CANDIDATE_NOTIFICATION));
    }
}
