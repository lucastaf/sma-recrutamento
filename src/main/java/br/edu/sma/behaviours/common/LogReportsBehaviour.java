package br.edu.sma.behaviours.common;

import java.util.Arrays;

import br.edu.sma.agents.AbstractSmaAgent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;

/**
 * Sensor: recebe os relatórios (INFORM / FAILURE) das conversas informadas e registra no log.
 * Evita que respostas fiquem acumuladas na fila do agente.
 */
public class LogReportsBehaviour extends CyclicBehaviour {
    private final AbstractSmaAgent agent;
    private final MessageTemplate template;

    public LogReportsBehaviour(AbstractSmaAgent agent, String... conversationIds) {
        super(agent);
        this.agent = agent;
        MessageTemplate conversas = Arrays.stream(conversationIds)
            .map(MessageTemplate::MatchConversationId)
            .reduce(MessageTemplate::or)
            .orElseThrow();
        this.template = MessageTemplate.and(conversas, MessageTemplate.or(
            MessageTemplate.MatchPerformative(ACLMessage.INFORM),
            MessageTemplate.MatchPerformative(ACLMessage.FAILURE)));
    }

    @Override
    public void action() {
        ACLMessage message = myAgent.receive(template);
        if (message == null) {
            block();
            return;
        }
        String performativa = ACLMessage.getPerformative(message.getPerformative());
        if (message.getPerformative() == ACLMessage.FAILURE) {
            agent.log().warn("{} de {} [{}]: {}", performativa, message.getSender().getLocalName(),
                message.getConversationId(), message.getContent());
        } else {
            agent.log().info("{} de {} [{}]: {}", performativa, message.getSender().getLocalName(),
                message.getConversationId(), message.getContent());
        }
    }
}
