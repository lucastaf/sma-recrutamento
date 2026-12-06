package br.edu.sma.behaviours.scheduling;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;

public class FindAvailabilityBehaviour extends CyclicBehaviour {
    public FindAvailabilityBehaviour(Agent agent) {
        super(agent);
    }

    @Override
    public void action() {
        ACLMessage message = myAgent.receive();

        if (message == null) {
            block();
            return;
        }

        System.out.println("Solicitação de agendamento recebida: " + message.getContent());
        // TODO: consultar AvailabilityService e responder ao solicitante.
    }
}
