package br.edu.sma.agents.scheduling;

import br.edu.sma.agents.messaging.AclMessages;
import br.edu.sma.agents.messaging.Conversations;
import br.edu.sma.agents.messaging.MessageHandlerBehaviour;
import br.edu.sma.agents.messaging.Payloads.CandidateRef;
import br.edu.sma.agents.messaging.Payloads.SchedulingOutcome;
import br.edu.sma.interview.SchedulingResult;
import br.edu.sma.interview.SchedulingService;
import br.edu.sma.notification.NotificationType;
import br.edu.sma.shared.BusinessTime;
import jade.core.Agent;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;

class ScheduleInterviewBehaviour extends MessageHandlerBehaviour {
    private final SchedulingService scheduling;

    ScheduleInterviewBehaviour(Agent agent, SchedulingService scheduling) {
        super(agent, MessageTemplate.and(
                MessageTemplate.MatchConversationId(Conversations.INTERVIEW_SCHEDULING),
                MessageTemplate.MatchPerformative(ACLMessage.REQUEST)));
        this.scheduling = scheduling;
    }

    @Override
    protected void handle(ACLMessage request) {
        int candidateId = AclMessages.read(request, CandidateRef.class).candidateId();
        SchedulingResult result;
        try {
            result = scheduling.schedule(candidateId);
        } catch (RuntimeException exception) {
            log.error("Agendamento da candidatura {} falhou", candidateId, exception);
            myAgent.send(AclMessages.reply(request, ACLMessage.FAILURE,
                    new SchedulingOutcome(candidateId, null, null)));
            return;
        }

        if (result instanceof SchedulingResult.Scheduled scheduled) {
            myAgent.send(AclMessages.reply(request, ACLMessage.INFORM, new SchedulingOutcome(candidateId,
                    scheduled.interviewId(), BusinessTime.toLocal(scheduled.scheduledAt()).toString())));
            myAgent.send(AclMessages.notification(candidateId, NotificationType.INTERVIEW_SCHEDULED));
        } else {
            myAgent.send(AclMessages.reply(request, ACLMessage.REFUSE,
                    new SchedulingOutcome(candidateId, null, null)));
            myAgent.send(AclMessages.notification(candidateId, NotificationType.INTERVIEW_LIMIT_REACHED));
        }
    }
}
