package br.edu.sma.behaviours.communication;

import br.edu.sma.agents.AbstractSmaAgent;
import br.edu.sma.agents.AgentRole;
import br.edu.sma.communication.AclJson;
import br.edu.sma.communication.ConversationProtocol;
import br.edu.sma.communication.MessageFactory;
import br.edu.sma.communication.payload.CandidateReply;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;

/**
 * Sensor das respostas dos candidatos: registra a resposta recebida e a encaminha ao agente de
 * agendamento (PROPOSE). Também recebe a decisão dele (ACCEPT / REJECT_PROPOSAL) para o log.
 */
public class ReceiveCandidateReplyBehaviour extends CyclicBehaviour {
    private final AbstractSmaAgent agent;
    private final MessageTemplate template = MessageTemplate.MatchConversationId(ConversationProtocol.CANDIDATE_REPLY);

    public ReceiveCandidateReplyBehaviour(AbstractSmaAgent agent) {
        super(agent);
        this.agent = agent;
    }

    @Override
    public void action() {
        ACLMessage message = myAgent.receive(template);
        if (message == null) {
            block();
            return;
        }
        switch (message.getPerformative()) {
            case ACLMessage.INFORM -> encaminhar(message);
            case ACLMessage.ACCEPT_PROPOSAL -> agent.log().info("Agendamento aceitou a resposta: {}", message.getContent());
            case ACLMessage.REJECT_PROPOSAL -> agent.log().info("Agendamento recusou a resposta: {}", message.getContent());
            default -> agent.log().warn("{} [{}]: {}", ACLMessage.getPerformative(message.getPerformative()),
                message.getConversationId(), message.getContent());
        }
    }

    private void encaminhar(ACLMessage inform) {
        long proposalId = AclJson.read(inform, CandidateReply.class).proposalId();
        try {
            agent.services().notifications().registrarResposta(proposalId);
            agent.sendTo(AgentRole.AGENDAMENTO, MessageFactory.message(ACLMessage.PROPOSE,
                ConversationProtocol.CANDIDATE_REPLY, new CandidateReply(proposalId)));
        } catch (RuntimeException e) {
            agent.log().warn("Resposta da proposta {} não encaminhada: {}", proposalId, e.getMessage());
        }
    }
}
