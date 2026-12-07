package br.edu.sma.behaviours.common;

import br.edu.sma.agents.AbstractSmaAgent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;

import java.util.Arrays;

/**
 * Sensor: recebe as respostas (INFORM, FAILURE, REFUSE) dos pedidos que o agente fez a outros agentes
 * nas conversas informadas e as registra no log, sem deixá-las acumular na fila do agente.
 */
public class LogReportsBehaviour extends CyclicBehaviour {
    private final AbstractSmaAgent agent;
    private final MessageTemplate template;

    public LogReportsBehaviour(AbstractSmaAgent agent, String... conversationIds) {
        super(agent);
        this.agent = agent;
        MessageTemplate conversations = Arrays.stream(conversationIds)
                .map(MessageTemplate::MatchConversationId)
                .reduce(MessageTemplate::or)
                .orElseThrow();
        MessageTemplate replies = MessageTemplate.or(
                MessageTemplate.MatchPerformative(ACLMessage.INFORM),
                MessageTemplate.or(MessageTemplate.MatchPerformative(ACLMessage.FAILURE),
                        MessageTemplate.MatchPerformative(ACLMessage.REFUSE)));
        this.template = MessageTemplate.and(conversations, replies);
    }

    @Override
    public void action() {
        ACLMessage message = myAgent.receive(template);
        if (message == null) {
            block();
            return;
        }
        String performative = ACLMessage.getPerformative(message.getPerformative());
        if (message.getPerformative() == ACLMessage.INFORM) {
            agent.log().info("{} de {} [{}]: {}", performative, message.getSender().getLocalName(),
                    message.getConversationId(), message.getContent());
        } else {
            agent.log().warn("{} de {} [{}]: {}", performative, message.getSender().getLocalName(),
                    message.getConversationId(), message.getContent());
        }
    }
}
