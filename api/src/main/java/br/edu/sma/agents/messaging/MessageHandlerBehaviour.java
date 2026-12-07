package br.edu.sma.agents.messaging;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Comportamento cíclico que consome as mensagens de um template e isola falhas por mensagem. */
public abstract class MessageHandlerBehaviour extends CyclicBehaviour {
    protected final Logger log = LoggerFactory.getLogger(getClass());
    private final MessageTemplate template;

    protected MessageHandlerBehaviour(Agent agent, MessageTemplate template) {
        super(agent);
        this.template = template;
    }

    @Override
    public final void action() {
        ACLMessage message = myAgent.receive(template);
        if (message == null) {
            block();
            return;
        }
        try {
            handle(message);
        } catch (RuntimeException exception) {
            log.error("Agente {} falhou ao tratar {} de {}", myAgent.getLocalName(),
                    message.getConversationId(), message.getSender().getLocalName(), exception);
        }
    }

    protected abstract void handle(ACLMessage message);
}
