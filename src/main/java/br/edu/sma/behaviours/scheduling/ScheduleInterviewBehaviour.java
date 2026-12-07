package br.edu.sma.behaviours.scheduling;

import br.edu.sma.agents.AbstractSmaAgent;
import br.edu.sma.agents.AgentRole;
import br.edu.sma.communication.AclJson;
import br.edu.sma.communication.ConversationProtocol;
import br.edu.sma.communication.MessageFactory;
import br.edu.sma.communication.payload.NotificationRequest;
import br.edu.sma.communication.payload.SchedulingReport;
import br.edu.sma.communication.payload.SchedulingRequest;
import br.edu.sma.domain.Interview;
import br.edu.sma.domain.MessageType;
import br.edu.sma.service.SchedulingService.ProposalCreated;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;

/**
 * Sensor: recebe pedidos de agendamento (REQUEST). Atuador: reserva horários livres no ambiente
 * (agenda dos entrevistadores) e pede ao agente de comunicação o convite, a remarcação ou o cancelamento.
 */
public class ScheduleInterviewBehaviour extends CyclicBehaviour {
    private final AbstractSmaAgent agent;
    private final MessageTemplate template = MessageTemplate.and(
        MessageTemplate.MatchConversationId(ConversationProtocol.INTERVIEW_SCHEDULING),
        MessageTemplate.MatchPerformative(ACLMessage.REQUEST));

    public ScheduleInterviewBehaviour(AbstractSmaAgent agent) {
        super(agent);
        this.agent = agent;
    }

    @Override
    public void action() {
        ACLMessage request = myAgent.receive(template);
        if (request == null) {
            block();
            return;
        }
        SchedulingRequest pedido = AclJson.read(request, SchedulingRequest.class);
        var scheduling = agent.services().scheduling();
        try {
            SchedulingReport resultado = switch (pedido.acao()) {
                case AGENDAR -> convidar(MessageType.CONVITE, scheduling.iniciarAgendamento(pedido.applicationId()), pedido);
                case REPROPOR -> convidar(MessageType.CONVITE, scheduling.novaProposta(pedido.applicationId()), pedido);
                case REAGENDAR -> convidar(MessageType.REAGENDAMENTO, scheduling.reagendar(pedido.interviewId()), pedido);
                case CANCELAR -> {
                    Interview entrevista = scheduling.cancelar(pedido.interviewId());
                    notificar(NotificationRequest.entrevista(MessageType.CANCELAMENTO, entrevista.applicationId(),
                        entrevista.id()));
                    yield new SchedulingReport(pedido.acao(), entrevista.applicationId(), null, entrevista.id(), null);
                }
            };
            myAgent.send(MessageFactory.reply(request, ACLMessage.INFORM, resultado));
        } catch (RuntimeException e) {
            agent.log().warn("Pedido de agendamento {} falhou: {}", pedido, e.getMessage());
            myAgent.send(MessageFactory.reply(request, ACLMessage.FAILURE, new SchedulingReport(pedido.acao(),
                pedido.applicationId(), null, pedido.interviewId(), e.getMessage())));
        }
    }

    private SchedulingReport convidar(MessageType tipo, ProposalCreated proposta, SchedulingRequest pedido) {
        notificar(NotificationRequest.proposta(tipo, proposta.applicationId(), proposta.proposalId(), proposta.token()));
        return new SchedulingReport(pedido.acao(), proposta.applicationId(), proposta.proposalId(), null, null);
    }

    private void notificar(NotificationRequest notificacao) {
        agent.sendTo(AgentRole.COMUNICACAO,
            MessageFactory.request(ConversationProtocol.CANDIDATE_NOTIFICATION, notificacao));
    }
}
