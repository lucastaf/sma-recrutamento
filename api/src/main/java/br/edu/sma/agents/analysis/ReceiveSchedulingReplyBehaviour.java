package br.edu.sma.agents.analysis;

import br.edu.sma.agents.messaging.AclMessages;
import br.edu.sma.agents.messaging.Conversations;
import br.edu.sma.agents.messaging.MessageHandlerBehaviour;
import br.edu.sma.agents.messaging.Payloads.SchedulingOutcome;
import br.edu.sma.notification.NotificationType;
import jade.core.Agent;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;

/**
 * Fecha o protocolo de pedido: registra a resposta do agendamento (INFORM agendada, REFUSE por limite).
 * Em FAILURE o agendamento não notificou ninguém, então a análise encerra a candidatura com falha técnica.
 */
class ReceiveSchedulingReplyBehaviour extends MessageHandlerBehaviour {

    ReceiveSchedulingReplyBehaviour(Agent agent) {
        super(agent, MessageTemplate.and(
                MessageTemplate.MatchConversationId(Conversations.INTERVIEW_SCHEDULING),
                MessageTemplate.or(
                        MessageTemplate.MatchPerformative(ACLMessage.INFORM),
                        MessageTemplate.or(
                                MessageTemplate.MatchPerformative(ACLMessage.REFUSE),
                                MessageTemplate.MatchPerformative(ACLMessage.FAILURE)))));
    }

    @Override
    protected void handle(ACLMessage message) {
        SchedulingOutcome outcome = AclMessages.read(message, SchedulingOutcome.class);
        switch (message.getPerformative()) {
            case ACLMessage.INFORM -> log.info("Candidatura {} com entrevista {} em {}", outcome.candidateId(),
                    outcome.interviewId(), outcome.scheduledAt());
            case ACLMessage.REFUSE -> log.info("Candidatura {} aprovada, mas a vaga atingiu o limite de entrevistas",
                    outcome.candidateId());
            default -> {
                log.error("Agendamento da candidatura {} falhou; encerrando com falha técnica", outcome.candidateId());
                myAgent.send(AclMessages.notification(outcome.candidateId(), NotificationType.ANALYSIS_FAILED));
            }
        }
    }
}
