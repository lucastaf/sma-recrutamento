package br.edu.sma.behaviours.scheduling;

import br.edu.sma.agents.AbstractSmaAgent;
import br.edu.sma.agents.AgentRole;
import br.edu.sma.communication.AclJson;
import br.edu.sma.communication.ConversationProtocol;
import br.edu.sma.communication.MessageFactory;
import br.edu.sma.communication.payload.NotificationRequest;
import br.edu.sma.communication.payload.Report;
import br.edu.sma.communication.payload.SchedulingReport;
import br.edu.sma.communication.payload.SchedulingRequest;
import br.edu.sma.service.SchedulingService.Outcome;
import br.edu.sma.service.notification.NotificationType;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;

/**
 * Sensor: recebe o pedido de agendamento (REQUEST) de uma candidatura aprovada. Atuador: cria a entrevista no
 * ambiente (checagem do limite e criação são atômicas) e responde INFORM (marcada) ou REFUSE (limite atingido),
 * pedindo o e-mail correspondente ao agente de comunicação.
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
        Integer id = AclJson.read(request, SchedulingRequest.class).candidateId();
        try {
            Outcome outcome = agent.services().scheduling().schedule(id);
            if (outcome instanceof Outcome.Scheduled scheduled) {
                agent.log().info("Candidatura {}: entrevista {} marcada para {}", id, scheduled.scheduleId(),
                        scheduled.time());
                myAgent.send(MessageFactory.reply(request, ACLMessage.INFORM,
                        new SchedulingReport(id, scheduled.scheduleId(), scheduled.time(), null)));
                notifyCandidate(id, NotificationType.ENTREVISTA_MARCADA);
            } else if (outcome instanceof Outcome.LimitReached limit) {
                agent.log().info("Candidatura {}: limite de {} entrevistas da vaga atingido", id, limit.maxSchedules());
                myAgent.send(MessageFactory.reply(request, ACLMessage.REFUSE,
                        new SchedulingReport(id, null, null, "limite de entrevistas da vaga atingido")));
                notifyCandidate(id, NotificationType.LIMITE_ATINGIDO);
            } else {
                myAgent.send(MessageFactory.reply(request, ACLMessage.FAILURE,
                        new Report(id, "nenhum horário livre na agenda")));
            }
        } catch (RuntimeException e) {
            agent.log().warn("Candidatura {}: agendamento falhou: {}", id, e.getMessage());
            myAgent.send(MessageFactory.reply(request, ACLMessage.FAILURE, new Report(id, e.getMessage())));
        }
    }

    private void notifyCandidate(Integer id, NotificationType type) {
        agent.sendTo(AgentRole.COMUNICACAO, MessageFactory.request(ConversationProtocol.CANDIDATE_NOTIFICATION,
                new NotificationRequest(id, type, true)));
    }
}
