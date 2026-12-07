package br.edu.sma.agents.analysis;

import br.edu.sma.agents.AgentNames;
import br.edu.sma.agents.messaging.AclMessages;
import br.edu.sma.agents.messaging.Conversations;
import br.edu.sma.agents.messaging.MessageHandlerBehaviour;
import br.edu.sma.agents.messaging.Payloads.CandidateRef;
import br.edu.sma.analysis.AnalysisService;
import br.edu.sma.analysis.CandidateAnalysis;
import br.edu.sma.notification.NotificationType;
import jade.core.Agent;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;

class AnalyzeResumeBehaviour extends MessageHandlerBehaviour {
    private final AnalysisService analysis;

    AnalyzeResumeBehaviour(Agent agent, AnalysisService analysis) {
        super(agent, MessageTemplate.and(
                MessageTemplate.MatchConversationId(Conversations.RESUME_ANALYSIS),
                MessageTemplate.MatchPerformative(ACLMessage.INFORM)));
        this.analysis = analysis;
    }

    @Override
    protected void handle(ACLMessage message) {
        CandidateRef candidate = AclMessages.read(message, CandidateRef.class);
        int candidateId = candidate.candidateId();

        CandidateAnalysis result;
        try {
            result = analysis.analyze(candidateId);
        } catch (RuntimeException exception) {
            log.warn("Análise da candidatura {} falhou: {}", candidateId, exception.getMessage());
            myAgent.send(AclMessages.notification(candidateId, NotificationType.ANALYSIS_FAILED));
            return;
        }

        if (result.isApproved()) {
            myAgent.send(AclMessages.notification(candidateId, NotificationType.INVITED));
            myAgent.send(AclMessages.to(AgentNames.SCHEDULING, ACLMessage.REQUEST,
                    Conversations.INTERVIEW_SCHEDULING, candidate));
        } else {
            myAgent.send(AclMessages.notification(candidateId, NotificationType.NOT_ADVANCED));
        }
    }
}
