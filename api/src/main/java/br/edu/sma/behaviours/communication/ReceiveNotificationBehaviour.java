package br.edu.sma.behaviours.communication;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;

public class ReceiveNotificationBehaviour extends CyclicBehaviour {
    public ReceiveNotificationBehaviour(Agent agent) {
        super(agent);
    }

    @Override
    public void action() {
        ACLMessage message = myAgent.receive();

        if (message == null) {
            block();
            return;
        }

        System.out.println("Notificação recebida: " + message.getContent());
        // TODO: chamar NotificationService para enviar a comunicação ao candidato.
    }
}
