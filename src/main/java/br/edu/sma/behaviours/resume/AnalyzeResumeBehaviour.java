package br.edu.sma.behaviours.resume;

import java.util.Optional;

import br.edu.sma.agents.AbstractSmaAgent;
import br.edu.sma.agents.AgentRole;
import br.edu.sma.communication.AclJson;
import br.edu.sma.communication.ConversationProtocol;
import br.edu.sma.communication.MessageFactory;
import br.edu.sma.communication.payload.AnalysisReport;
import br.edu.sma.communication.payload.AnalysisRequest;
import br.edu.sma.communication.payload.NotificationRequest;
import br.edu.sma.domain.Analysis;
import br.edu.sma.domain.MessageType;
import br.edu.sma.service.AnalysisService.AnalysisTask;
import br.edu.sma.service.analysis.AnalysisOutcome;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;

/**
 * Sensor: recebe o pedido de análise (REQUEST). Atuador: registra a análise no ambiente, responde ao
 * portal (INFORM / FAILURE) e pede ao agente de comunicação o aviso de recebimento ao candidato.
 * Roda em thread dedicada porque a chamada à LLM pode levar alguns segundos.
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
        long applicationId = AclJson.read(request, AnalysisRequest.class).applicationId();
        var services = agent.services();
        try {
            Optional<AnalysisTask> task = services.analysis().iniciar(applicationId);
            if (task.isEmpty()) {
                myAgent.send(MessageFactory.reply(request, ACLMessage.INFORM,
                    new AnalysisReport(applicationId, null, null, "candidatura já analisada")));
                return;
            }
            agent.log().info("Analisando candidatura {} com '{}'", applicationId, services.analyzer().nome());
            AnalysisOutcome outcome = services.analyzer().analyze(task.get().vaga(),
                task.get().candidatura().textoCurriculo());
            Analysis analysis = services.analysis().salvar(applicationId, outcome);

            myAgent.send(MessageFactory.reply(request, ACLMessage.INFORM,
                new AnalysisReport(applicationId, analysis.nota(), analysis.analisador(), null)));
            agent.sendTo(AgentRole.COMUNICACAO, MessageFactory.request(ConversationProtocol.CANDIDATE_NOTIFICATION,
                NotificationRequest.simples(MessageType.RECEBIMENTO, applicationId)));
        } catch (Exception e) {
            agent.log().warn("Falha ao analisar a candidatura {}: {}", applicationId, e.getMessage());
            try {
                services.analysis().marcarErro(applicationId);
            } catch (RuntimeException ignored) {
                // a candidatura pode não estar mais em análise
            }
            myAgent.send(MessageFactory.reply(request, ACLMessage.FAILURE,
                new AnalysisReport(applicationId, null, null, e.getMessage())));
        }
    }
}
