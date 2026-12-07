package br.edu.sma.behaviours.portal;

import java.util.EnumSet;

import br.edu.sma.agents.AbstractSmaAgent;
import br.edu.sma.agents.AgentRole;
import br.edu.sma.communication.ConversationProtocol;
import br.edu.sma.communication.MessageFactory;
import br.edu.sma.communication.payload.AnalysisRequest;
import br.edu.sma.communication.payload.CandidateReply;
import br.edu.sma.domain.ApplicationStatus;
import br.edu.sma.domain.JobApplication;
import jade.core.behaviours.OneShotBehaviour;
import jade.lang.acl.ACLMessage;

/**
 * Na inicialização, percebe o trabalho que ficou pendente no ambiente (ex.: a aplicação caiu antes de
 * uma análise terminar) e o reenvia. O status no banco funciona como fila persistente.
 */
public class RecoverPendingWorkBehaviour extends OneShotBehaviour {
    private final AbstractSmaAgent agent;

    public RecoverPendingWorkBehaviour(AbstractSmaAgent agent) {
        super(agent);
        this.agent = agent;
    }

    @Override
    public void action() {
        var pendentes = agent.services().applications()
            .listarPorStatus(EnumSet.of(ApplicationStatus.RECEBIDO, ApplicationStatus.EM_ANALISE));
        for (JobApplication app : pendentes) {
            agent.sendTo(AgentRole.ANALISE,
                MessageFactory.request(ConversationProtocol.RESUME_ANALYSIS, new AnalysisRequest(app.id())));
        }
        var respostas = agent.services().scheduling().respostasNaoProcessadas();
        for (Long proposalId : respostas) {
            agent.sendTo(AgentRole.COMUNICACAO, MessageFactory.message(ACLMessage.INFORM,
                ConversationProtocol.CANDIDATE_REPLY, new CandidateReply(proposalId)));
        }
        if (!pendentes.isEmpty() || !respostas.isEmpty()) {
            agent.log().info("Retomando trabalho pendente: {} análise(s), {} resposta(s) de candidato",
                pendentes.size(), respostas.size());
        }
    }
}
