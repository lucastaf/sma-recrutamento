package br.edu.sma.behaviours.resume;

import br.edu.sma.communication.ConversationProtocol;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;

/** Recebe a resposta do agente de agendamento ao pedido de demonstração. */
public class ReceiveInterviewAvailabilityResponseBehaviour extends CyclicBehaviour {
    private final MessageTemplate template;

    public ReceiveInterviewAvailabilityResponseBehaviour(Agent agent) {
        super(agent);
        template = MessageTemplate.and(
            MessageTemplate.MatchConversationId(ConversationProtocol.INTERVIEW_REQUEST),
            MessageTemplate.MatchPerformative(ACLMessage.INFORM)
        );
    }

    @Override
    public void action() {
        ACLMessage response = myAgent.receive(template);
        if (response == null) {
            block();
            return;
        }

        System.out.println("Resposta de disponibilidade recebida de "
            + response.getSender().getLocalName() + ": " + response.getContent());
    }
}
