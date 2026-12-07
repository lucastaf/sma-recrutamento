package br.edu.sma.behaviours.portal;

import br.edu.sma.agents.AbstractSmaAgent;
import br.edu.sma.agents.AgentRole;
import br.edu.sma.communication.ConversationProtocol;
import br.edu.sma.communication.MessageFactory;
import br.edu.sma.communication.payload.AnalysisRequest;
import br.edu.sma.communication.payload.CandidateReply;
import br.edu.sma.communication.payload.NotificationRequest;
import br.edu.sma.communication.payload.SchedulingAction;
import br.edu.sma.communication.payload.SchedulingRequest;
import br.edu.sma.domain.MessageType;
import br.edu.sma.web.WebEvent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;

/**
 * Sensor do mundo externo: lê os eventos que a API entrega por O2A e os traduz em mensagens ACL
 * para o agente responsável. A única regra aplicada aqui é a decisão do RH (selecionar/rejeitar).
 */
public class WebEventBehaviour extends CyclicBehaviour {
    private final AbstractSmaAgent agent;

    public WebEventBehaviour(AbstractSmaAgent agent) {
        super(agent);
        this.agent = agent;
    }

    @Override
    public void action() {
        Object event = myAgent.getO2AObject();
        if (event == null) {
            block(200);
            return;
        }
        try {
            handle((WebEvent) event);
        } catch (RuntimeException e) {
            agent.log().warn("Evento {} não processado: {}", event, e.getMessage());
        }
    }

    private void handle(WebEvent event) {
        agent.log().info("Evento recebido da API: {}", event);
        if (event instanceof WebEvent.CurriculoEnviado e) {
            agent.sendTo(AgentRole.ANALISE,
                MessageFactory.request(ConversationProtocol.RESUME_ANALYSIS, new AnalysisRequest(e.applicationId())));
        } else if (event instanceof WebEvent.CandidatoSelecionado e) {
            agent.services().applications().selecionar(e.applicationId());
            pedirAgendamento(SchedulingAction.AGENDAR, e.applicationId(), null);
        } else if (event instanceof WebEvent.CandidatoRejeitado e) {
            agent.services().applications().rejeitar(e.applicationId());
            agent.sendTo(AgentRole.COMUNICACAO, MessageFactory.request(ConversationProtocol.CANDIDATE_NOTIFICATION,
                NotificationRequest.simples(MessageType.REJEICAO, e.applicationId())));
        } else if (event instanceof WebEvent.NovaProposta e) {
            pedirAgendamento(SchedulingAction.REPROPOR, e.applicationId(), null);
        } else if (event instanceof WebEvent.ReagendarEntrevista e) {
            pedirAgendamento(SchedulingAction.REAGENDAR, null, e.interviewId());
        } else if (event instanceof WebEvent.CancelarEntrevista e) {
            pedirAgendamento(SchedulingAction.CANCELAR, null, e.interviewId());
        } else if (event instanceof WebEvent.RespostaCandidato e) {
            agent.sendTo(AgentRole.COMUNICACAO, MessageFactory.message(ACLMessage.INFORM,
                ConversationProtocol.CANDIDATE_REPLY, new CandidateReply(e.proposalId())));
        }
    }

    private void pedirAgendamento(SchedulingAction acao, Long applicationId, Long interviewId) {
        agent.sendTo(AgentRole.AGENDAMENTO, MessageFactory.request(ConversationProtocol.INTERVIEW_SCHEDULING,
            new SchedulingRequest(acao, applicationId, interviewId)));
    }
}
