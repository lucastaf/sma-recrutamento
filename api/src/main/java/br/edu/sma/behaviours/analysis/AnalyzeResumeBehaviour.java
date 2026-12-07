package br.edu.sma.behaviours.analysis;

import br.edu.sma.agents.AbstractSmaAgent;
import br.edu.sma.agents.AgentRole;
import br.edu.sma.communication.AclJson;
import br.edu.sma.communication.ConversationProtocol;
import br.edu.sma.communication.MessageFactory;
import br.edu.sma.communication.payload.AnalysisRequest;
import br.edu.sma.communication.payload.NotificationRequest;
import br.edu.sma.communication.payload.Report;
import br.edu.sma.communication.payload.SchedulingRequest;
import br.edu.sma.service.AnalysisService;
import br.edu.sma.service.notification.NotificationType;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;

/**
 * Sensor: recebe o pedido de análise (REQUEST). Atuador: persiste os scores e encaminha a candidatura ao
 * agendamento (score final maior que o mínimo) ou pede o e-mail de "não avançou". Roda em thread dedicada porque
 * a chamada à LLM e aos embeddings é lenta. Se um modelo falhar, nada é salvo e a candidatura segue EM_ANDAMENTO.
 */
public class AnalyzeResumeBehaviour extends CyclicBehaviour {
    private final AbstractSmaAgent agent;
    private final MessageTemplate template = MessageTemplate.and(
            MessageTemplate.MatchConversationId(ConversationProtocol.RESUME_ANALYSIS),
            MessageTemplate.MatchPerformative(ACLMessage.REQUEST));

    public AnalyzeResumeBehaviour(AbstractSmaAgent agent) {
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
        AnalysisRequest data = AclJson.read(request, AnalysisRequest.class);
        Integer id = data.candidateId();
        try {
            AnalysisService.Outcome outcome = agent.services().analysis().analyze(data);
            agent.log().info("Candidatura {}: score final {} (mínimo {}) -> {}", id, outcome.finalScore(),
                    data.opening().minScore(), outcome.approved() ? "aprovada" : "não avança");
            myAgent.send(MessageFactory.reply(request, ACLMessage.INFORM,
                    new Report(id, "score final " + outcome.finalScore())));
            if (outcome.approved()) {
                notifyCandidate(id, NotificationType.CONVITE, false);
                agent.sendTo(AgentRole.AGENDAMENTO, MessageFactory.request(
                        ConversationProtocol.INTERVIEW_SCHEDULING, new SchedulingRequest(id, outcome.finalScore())));
            } else {
                notifyCandidate(id, NotificationType.NAO_AVANCOU, true);
            }
        } catch (Exception e) {
            agent.log().warn("Candidatura {}: análise falhou, nada foi salvo: {}", id, e.getMessage());
            myAgent.send(MessageFactory.reply(request, ACLMessage.FAILURE, new Report(id, e.getMessage())));
        }
    }

    private void notifyCandidate(Integer id, NotificationType type, boolean finalizes) {
        agent.sendTo(AgentRole.COMUNICACAO, MessageFactory.request(ConversationProtocol.CANDIDATE_NOTIFICATION,
                new NotificationRequest(id, type, finalizes)));
    }
}
