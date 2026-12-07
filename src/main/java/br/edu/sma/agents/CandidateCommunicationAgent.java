package br.edu.sma.agents;

import br.edu.sma.behaviours.common.LogReportsBehaviour;
import br.edu.sma.behaviours.communication.InterviewReminderBehaviour;
import br.edu.sma.behaviours.communication.ReceiveCandidateReplyBehaviour;
import br.edu.sma.behaviours.communication.SendNotificationBehaviour;
import br.edu.sma.communication.ConversationProtocol;

/**
 * Agente de comunicação: envia convites, confirmações, lembretes e avisos aos candidatos
 * e recebe as respostas deles.
 */
public class CandidateCommunicationAgent extends AbstractSmaAgent {

    @Override
    protected AgentRole role() {
        return AgentRole.COMUNICACAO;
    }

    @Override
    protected void configureBehaviours() {
        // O envio SMTP pode demorar: roda em thread dedicada.
        addThreadedBehaviour(new SendNotificationBehaviour(this));
        addBehaviour(new ReceiveCandidateReplyBehaviour(this));
        addBehaviour(new InterviewReminderBehaviour(this, 60_000));
        addBehaviour(new LogReportsBehaviour(this, ConversationProtocol.CANDIDATE_NOTIFICATION));
    }
}
