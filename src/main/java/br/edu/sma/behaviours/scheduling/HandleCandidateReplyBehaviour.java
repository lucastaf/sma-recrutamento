package br.edu.sma.behaviours.scheduling;

import br.edu.sma.agents.AbstractSmaAgent;
import br.edu.sma.agents.AgentRole;
import br.edu.sma.communication.AclJson;
import br.edu.sma.communication.ConversationProtocol;
import br.edu.sma.communication.MessageFactory;
import br.edu.sma.communication.payload.CandidateReply;
import br.edu.sma.communication.payload.NotificationRequest;
import br.edu.sma.communication.payload.ReplyDecision;
import br.edu.sma.domain.MessageType;
import br.edu.sma.service.SchedulingService.ReplyOutcome;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;

/**
 * Sensor: recebe a resposta do candidato (PROPOSE) encaminhada pelo agente de comunicação.
 * Antes de confirmar, reavalia o ambiente: o horário pode ter sido ocupado nesse meio tempo
 * (ambiente dinâmico). Responde ACCEPT_PROPOSAL (e pede a confirmação) ou REJECT_PROPOSAL (e propõe
 * novos horários).
 */
public class HandleCandidateReplyBehaviour extends CyclicBehaviour {
    private final AbstractSmaAgent agent;
    private final MessageTemplate template = MessageTemplate.and(
        MessageTemplate.MatchConversationId(ConversationProtocol.CANDIDATE_REPLY),
        MessageTemplate.MatchPerformative(ACLMessage.PROPOSE));

    public HandleCandidateReplyBehaviour(AbstractSmaAgent agent) {
        super(agent);
        this.agent = agent;
    }

    @Override
    public void action() {
        ACLMessage propose = myAgent.receive(template);
        if (propose == null) {
            block();
            return;
        }
        long proposalId = AclJson.read(propose, CandidateReply.class).proposalId();
        try {
            ReplyOutcome outcome = agent.services().scheduling().processarResposta(proposalId);
            if (outcome.aceita()) {
                myAgent.send(MessageFactory.reply(propose, ACLMessage.ACCEPT_PROPOSAL,
                    new ReplyDecision(proposalId, outcome.interviewId(), null)));
                notificar(NotificationRequest.entrevista(MessageType.CONFIRMACAO, outcome.applicationId(),
                    outcome.interviewId()));
            } else {
                myAgent.send(MessageFactory.reply(propose, ACLMessage.REJECT_PROPOSAL,
                    new ReplyDecision(proposalId, null, outcome.motivo())));
                if (outcome.novaProposta() != null) {
                    var nova = outcome.novaProposta();
                    notificar(NotificationRequest.proposta(MessageType.CONVITE, nova.applicationId(),
                        nova.proposalId(), nova.token()));
                } else {
                    agent.log().warn("Sem horários livres para nova proposta à candidatura {}", outcome.applicationId());
                }
            }
        } catch (RuntimeException e) {
            agent.log().warn("Resposta da proposta {} não processada: {}", proposalId, e.getMessage());
            myAgent.send(MessageFactory.reply(propose, ACLMessage.FAILURE,
                new ReplyDecision(proposalId, null, e.getMessage())));
        }
    }

    private void notificar(NotificationRequest notificacao) {
        agent.sendTo(AgentRole.COMUNICACAO,
            MessageFactory.request(ConversationProtocol.CANDIDATE_NOTIFICATION, notificacao));
    }
}
