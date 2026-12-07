package br.edu.sma.agents;

import br.edu.sma.behaviours.common.LogReportsBehaviour;
import br.edu.sma.behaviours.scheduling.ScheduleInterviewBehaviour;
import br.edu.sma.communication.ConversationProtocol;

/**
 * Agente de agendamento: para cada candidatura aprovada, respeita o limite de entrevistas da vaga e marca o
 * primeiro horário livre depois da aplicação, segundo a agenda configurada.
 */
public class InterviewSchedulingAgent extends AbstractSmaAgent {

    @Override
    protected AgentRole role() {
        return AgentRole.AGENDAMENTO;
    }

    @Override
    protected void configureBehaviours() {
        addBehaviour(new ScheduleInterviewBehaviour(this));
        addBehaviour(new LogReportsBehaviour(this, ConversationProtocol.CANDIDATE_NOTIFICATION));
    }
}
