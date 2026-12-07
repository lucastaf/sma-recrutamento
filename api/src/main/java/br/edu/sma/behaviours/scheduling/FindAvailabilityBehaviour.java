package br.edu.sma.behaviours.scheduling;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;
import br.edu.sma.communication.ConversationProtocol;
import br.edu.sma.communication.MessageFactory;

public class FindAvailabilityBehaviour extends CyclicBehaviour {
    private final MessageTemplate template;

    public FindAvailabilityBehaviour(Agent agent) {
        super(agent);
        template = MessageTemplate.and(
            MessageTemplate.MatchConversationId(ConversationProtocol.INTERVIEW_REQUEST),
            MessageTemplate.MatchPerformative(ACLMessage.REQUEST)
        );
    }

    @Override
    public void action() {
        ACLMessage message = myAgent.receive(template);

        if (message == null) {
            block();
            return;
        }

        System.out.println("Solicitação de agendamento recebida: " + message.getContent());
        ACLMessage response = MessageFactory.interviewResponse(
            message,
            "availability=available; proposed-slot=2026-12-10T10:00"
        );
        myAgent.send(response);
        System.out.println("Resposta de disponibilidade enviada para " + message.getSender().getLocalName());
    }
}
