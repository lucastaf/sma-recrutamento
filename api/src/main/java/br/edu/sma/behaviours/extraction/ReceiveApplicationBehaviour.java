package br.edu.sma.behaviours.extraction;

import br.edu.sma.agents.ResumeExtractionAgent;
import br.edu.sma.jade.ExtractionGateway.CandidateSubmitted;
import jade.core.behaviours.CyclicBehaviour;

/**
 * Sensor do mundo externo: lê as candidaturas que a API entrega por O2A e inicia a extração.
 * Roda em thread dedicada porque a leitura no MinIO e a extração do PDF são operações lentas.
 */
public class ReceiveApplicationBehaviour extends CyclicBehaviour {
    private final ResumeExtractionAgent agent;

    public ReceiveApplicationBehaviour(ResumeExtractionAgent agent) {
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
        if (event instanceof CandidateSubmitted submitted) {
            agent.process(submitted.candidateId());
        } else {
            agent.log().warn("Evento O2A desconhecido ignorado: {}", event);
        }
    }
}
