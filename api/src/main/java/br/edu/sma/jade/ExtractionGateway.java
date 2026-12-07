package br.edu.sma.jade;

import jade.wrapper.AgentController;
import jade.wrapper.StaleProxyException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Entrega novas candidaturas ao agente de extração pelo canal O2A (object-to-agent) do JADE.
 * A API não conhece ACL nem o DF: ela só avisa que há uma candidatura nova.
 */
@Component
public class ExtractionGateway {
    private static final Logger log = LoggerFactory.getLogger(ExtractionGateway.class);

    /** Evento enviado ao agente de extração. */
    public record CandidateSubmitted(Integer candidateId) {
    }

    private volatile AgentController extractionAgent;

    public void attach(AgentController controller) {
        this.extractionAgent = controller;
    }

    public void detach() {
        this.extractionAgent = null;
    }

    /**
     * Inicia o fluxo da candidatura. Se o JADE não estiver no ar, a candidatura continua EM_ANDAMENTO no banco
     * e é retomada na próxima inicialização.
     */
    public boolean submit(Integer candidateId) {
        AgentController controller = extractionAgent;
        if (controller == null) {
            log.warn("JADE indisponível: candidatura {} será processada na próxima inicialização", candidateId);
            return false;
        }
        try {
            controller.putO2AObject(new CandidateSubmitted(candidateId), AgentController.ASYNC);
            return true;
        } catch (StaleProxyException e) {
            log.warn("Agente de extração indisponível: candidatura {} ficará pendente ({})", candidateId, e.getMessage());
            return false;
        }
    }
}
