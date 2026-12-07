package br.edu.sma.behaviours.extraction;

import br.edu.sma.agents.AgentRole;
import br.edu.sma.agents.ResumeExtractionAgent;
import br.edu.sma.communication.ConversationProtocol;
import br.edu.sma.communication.MessageFactory;
import br.edu.sma.communication.payload.NotificationRequest;
import br.edu.sma.communication.payload.SchedulingRequest;
import br.edu.sma.service.AnalysisService;
import br.edu.sma.service.RecoveryService.Pending;
import br.edu.sma.service.notification.NotificationType;
import jade.core.behaviours.OneShotBehaviour;

import java.math.BigDecimal;

/**
 * Sensor + atuador na inicialização: retoma as candidaturas EM_ANDAMENTO que ficaram paradas (queda da aplicação,
 * Ollama fora do ar...) reenviando o pedido à etapa em que pararam, deduzida dos dados persistidos.
 */
public class RecoverPendingWorkBehaviour extends OneShotBehaviour {
    private final ResumeExtractionAgent agent;

    public RecoverPendingWorkBehaviour(ResumeExtractionAgent agent) {
        super(agent);
        this.agent = agent;
    }

    @Override
    public void action() {
        var services = agent.services();
        try {
            var pending = services.recovery().pending();
            if (pending.isEmpty()) {
                return;
            }
            agent.log().info("Retomando {} candidatura(s) em andamento", pending.size());
            for (Pending item : pending) {
                resume(item, services.analysis());
            }
        } catch (RuntimeException e) {
            agent.log().warn("Não foi possível retomar candidaturas pendentes: {}", e.getMessage());
        }
    }

    private void resume(Pending item, AnalysisService analysis) {
        Integer id = item.candidateId();
        agent.log().info("Candidatura {}: retomando na etapa {}", id, item.stage());
        switch (item.stage()) {
            case EXTRACT -> agent.process(id);
            case ANALYZE -> agent.process(id);
            case SCHEDULE -> agent.sendTo(AgentRole.AGENDAMENTO, MessageFactory.request(
                    ConversationProtocol.INTERVIEW_SCHEDULING, new SchedulingRequest(id, BigDecimal.ZERO)));
            case NOTIFY_SCHEDULED -> notify(id, NotificationType.ENTREVISTA_MARCADA);
            case NOTIFY_REJECTED -> notify(id, NotificationType.NAO_AVANCOU);
        }
    }

    private void notify(Integer id, NotificationType type) {
        agent.sendTo(AgentRole.COMUNICACAO, MessageFactory.request(ConversationProtocol.CANDIDATE_NOTIFICATION,
                new NotificationRequest(id, type, true)));
    }
}
