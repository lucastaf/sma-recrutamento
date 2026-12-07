package br.edu.sma.agents.communication;

import br.edu.sma.agents.messaging.AclMessages;
import br.edu.sma.agents.messaging.Conversations;
import br.edu.sma.agents.messaging.MessageHandlerBehaviour;
import br.edu.sma.agents.messaging.Payloads.NotificationRequest;
import br.edu.sma.notification.NotificationService;
import jade.core.Agent;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;

class NotifyCandidateBehaviour extends MessageHandlerBehaviour {
    private final NotificationService notifications;

    NotifyCandidateBehaviour(Agent agent, NotificationService notifications) {
        super(agent, MessageTemplate.and(
                MessageTemplate.MatchConversationId(Conversations.CANDIDATE_NOTIFICATION),
                MessageTemplate.MatchPerformative(ACLMessage.INFORM)));
        this.notifications = notifications;
    }

    @Override
    protected void handle(ACLMessage message) {
        NotificationRequest request = AclMessages.read(message, NotificationRequest.class);
        notifications.notify(request.candidateId(), request.type());
        log.info("Email {} registrado para a candidatura {} (pedido de {})", request.type(),
                request.candidateId(), message.getSender().getLocalName());
    }
}
