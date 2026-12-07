package br.edu.sma.agents;

import br.edu.sma.behaviours.common.LogReportsBehaviour;
import br.edu.sma.behaviours.extraction.ReceiveApplicationBehaviour;
import br.edu.sma.behaviours.extraction.RecoverPendingWorkBehaviour;
import br.edu.sma.communication.ConversationProtocol;
import br.edu.sma.communication.MessageFactory;
import br.edu.sma.communication.payload.NotificationRequest;
import br.edu.sma.service.ExtractionService.ExtractionException;
import br.edu.sma.service.notification.NotificationType;

/**
 * Agente de extração: recebe a candidatura da API (O2A), extrai o texto do PDF (Apache PDFBox, sem LLM),
 * persiste o texto e só então pede a análise ao agente de análise.
 */
public class ResumeExtractionAgent extends AbstractSmaAgent {

    @Override
    protected AgentRole role() {
        return AgentRole.EXTRACAO;
    }

    @Override
    protected void configureBehaviours() {
        setEnabledO2ACommunication(true, 0);
        addThreadedBehaviour(new ReceiveApplicationBehaviour(this));
        addThreadedBehaviour(new RecoverPendingWorkBehaviour(this));
        addBehaviour(new LogReportsBehaviour(this, ConversationProtocol.RESUME_ANALYSIS,
                ConversationProtocol.CANDIDATE_NOTIFICATION));
    }

    /** Extrai o texto da candidatura e a encaminha à análise; PDF ilegível encerra o fluxo com aviso ao candidato. */
    public void process(Integer candidateId) {
        try {
            String text = services().extraction().extractAndSave(candidateId);
            var request = services().analysis().buildRequest(candidateId, text);
            sendTo(AgentRole.ANALISE, MessageFactory.request(ConversationProtocol.RESUME_ANALYSIS, request));
            log.info("Candidatura {}: texto extraído ({} caracteres), análise solicitada", candidateId, text.length());
        } catch (ExtractionException e) {
            log.warn("Candidatura {}: extração falhou ({}); candidato será avisado", candidateId, e.getMessage());
            sendTo(AgentRole.COMUNICACAO, MessageFactory.request(ConversationProtocol.CANDIDATE_NOTIFICATION,
                    new NotificationRequest(candidateId, NotificationType.CURRICULO_INVALIDO, true)));
        } catch (RuntimeException e) {
            log.warn("Candidatura {}: não processada agora, será retomada na próxima inicialização: {}",
                    candidateId, e.getMessage());
        }
    }
}
