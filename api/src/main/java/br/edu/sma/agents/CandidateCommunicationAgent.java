package br.edu.sma.agents;

import jade.core.Agent;
import br.edu.sma.behaviours.communication.ReceiveNotificationBehaviour;

public class CandidateCommunicationAgent extends Agent {
    @Override
    protected void setup() {
        System.out.println("Agente de comunicação iniciado: " + getAID().getName());
        addBehaviour(new ReceiveNotificationBehaviour(this));
    }
}
