package br.edu.sma.behaviours.communication;

import br.edu.sma.agents.AbstractSmaAgent;
import br.edu.sma.communication.AclJson;
import br.edu.sma.communication.ConversationProtocol;
import br.edu.sma.communication.MessageFactory;
import br.edu.sma.communication.payload.NotificationRequest;
import br.edu.sma.communication.payload.Report;
import br.edu.sma.service.NotificationService.SendResult;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;

/**
 * Sensor: recebe o pedido de notificação (REQUEST). Atuador: envia o e-mail ao candidato (SMTP), registra o envio
 * (e o erro técnico, se houver) e, se for a última etapa, conclui a candidatura. Roda em thread dedicada porque o
 * SMTP pode demorar. Não toma decisões de agendamento nem altera o status da candidatura fora da conclusão.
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
        NotificationRequest data = AclJson.read(request, NotificationRequest.class);
        try {
            SendResult result = agent.services().notifications()
                    .send(data.candidateId(), data.type(), data.finalizes());
            if (result.sent()) {
                agent.log().info("Candidatura {}: e-mail {} enviado{}", data.candidateId(), data.type(),
                        data.finalizes() ? " (processo concluído)" : "");
                myAgent.send(MessageFactory.reply(request, ACLMessage.INFORM,
                        new Report(data.candidateId(), data.type() + " enviado")));
            } else {
                myAgent.send(MessageFactory.reply(request, ACLMessage.FAILURE,
                        new Report(data.candidateId(), result.error())));
            }
        } catch (RuntimeException e) {
            agent.log().warn("Candidatura {}: notificação {} falhou: {}", data.candidateId(), data.type(), e.getMessage());
            myAgent.send(MessageFactory.reply(request, ACLMessage.FAILURE,
                    new Report(data.candidateId(), e.getMessage())));
        }
    }
}
