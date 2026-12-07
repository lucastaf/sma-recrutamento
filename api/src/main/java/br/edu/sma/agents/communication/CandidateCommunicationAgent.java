package br.edu.sma.agents.communication;

import br.edu.sma.agents.AgentArguments;
import br.edu.sma.notification.NotificationService;
import jade.core.Agent;

/** Agente de comunicação: envia os emails do processo, registra os envios e conclui a candidatura. */
public class CandidateCommunicationAgent extends Agent {
    @Override
    protected void setup() {
        NotificationService notifications = AgentArguments.require(this, NotificationService.class);
        addBehaviour(new NotifyCandidateBehaviour(this, notifications));
    }
}
