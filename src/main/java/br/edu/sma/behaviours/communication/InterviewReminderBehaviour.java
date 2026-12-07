package br.edu.sma.behaviours.communication;

import br.edu.sma.agents.AbstractSmaAgent;
import br.edu.sma.communication.ConversationProtocol;
import br.edu.sma.communication.MessageFactory;
import br.edu.sma.communication.payload.NotificationRequest;
import br.edu.sma.domain.Interview;
import br.edu.sma.domain.MessageType;
import jade.core.behaviours.TickerBehaviour;
import jade.lang.acl.ACLMessage;

/**
 * Sensor periódico: percebe entrevistas confirmadas nas próximas 24 h sem lembrete e pede a si mesmo
 * o envio do lembrete (o envio em si roda no behaviour de notificação, em thread dedicada).
 */
public class InterviewReminderBehaviour extends TickerBehaviour {
    private final AbstractSmaAgent agent;

    public InterviewReminderBehaviour(AbstractSmaAgent agent, long periodMillis) {
        super(agent, periodMillis);
        this.agent = agent;
    }

    @Override
    protected void onTick() {
        try {
            for (Interview entrevista : agent.services().notifications().reservarLembretesDevidos()) {
                ACLMessage request = MessageFactory.request(ConversationProtocol.CANDIDATE_NOTIFICATION,
                    NotificationRequest.entrevista(MessageType.LEMBRETE, entrevista.applicationId(), entrevista.id()));
                request.addReceiver(myAgent.getAID());
                myAgent.send(request);
            }
        } catch (RuntimeException e) {
            agent.log().warn("Falha ao verificar lembretes: {}", e.getMessage());
        }
    }
}
