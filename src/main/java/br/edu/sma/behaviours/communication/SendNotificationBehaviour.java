package br.edu.sma.behaviours.communication;

import br.edu.sma.agents.AbstractSmaAgent;
import br.edu.sma.communication.AclJson;
import br.edu.sma.communication.ConversationProtocol;
import br.edu.sma.communication.MessageFactory;
import br.edu.sma.communication.payload.NotificationReport;
import br.edu.sma.communication.payload.NotificationRequest;
import br.edu.sma.domain.MessageStatus;
import br.edu.sma.service.NotificationService.SendResult;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;

/**
 * Atuador: envia o e-mail pedido (convite, confirmação, lembrete, rejeição...), registra a comunicação
 * e informa o resultado a quem pediu (INFORM / FAILURE). Roda em thread dedicada por causa do SMTP.
 */
public class SendNotificationBehaviour extends CyclicBehaviour {
    private final AbstractSmaAgent agent;
    private final MessageTemplate template = MessageTemplate.and(
        MessageTemplate.MatchConversationId(ConversationProtocol.CANDIDATE_NOTIFICATION),
        MessageTemplate.MatchPerformative(ACLMessage.REQUEST));

    public SendNotificationBehaviour(AbstractSmaAgent agent) {
        super(agent);
        this.agent = agent;
    }

    @Override
    public void action() {
        ACLMessage request = myAgent.receive(template);
        if (request == null) {
            block();
            return;
        }
        NotificationRequest pedido = AclJson.read(request, NotificationRequest.class);
        try {
            SendResult result = agent.services().notifications().enviar(pedido.tipo(), pedido.applicationId(),
                pedido.proposalId(), pedido.token(), pedido.interviewId());
            boolean enviado = result.status() == MessageStatus.ENVIADO;
            agent.log().info("{} para a candidatura {}: {}", pedido.tipo(), pedido.applicationId(), result.status());
            myAgent.send(MessageFactory.reply(request, enviado ? ACLMessage.INFORM : ACLMessage.FAILURE,
                new NotificationReport(pedido.tipo(), pedido.applicationId(), result.messageId(), result.erro())));
        } catch (RuntimeException e) {
            agent.log().warn("Falha ao notificar a candidatura {}: {}", pedido.applicationId(), e.getMessage());
            myAgent.send(MessageFactory.reply(request, ACLMessage.FAILURE,
                new NotificationReport(pedido.tipo(), pedido.applicationId(), null, e.getMessage())));
        }
    }
}
