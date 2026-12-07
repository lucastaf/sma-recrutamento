package br.edu.sma.agents.extraction;

import br.edu.sma.agents.AgentArguments;
import br.edu.sma.extraction.ResumeExtractionService;
import jade.core.Agent;

/**
 * Agente de extração: recebe candidaturas da API (canal objeto-para-agente), extrai o texto do PDF com
 * PDFBox, persiste e só então avisa o agente de análise.
 */
public class ResumeExtractionAgent extends Agent {
    @Override
    protected void setup() {
        setEnabledO2ACommunication(true, 0);
        ResumeExtractionService extraction = AgentArguments.require(this, ResumeExtractionService.class);
        addBehaviour(new ExtractResumeBehaviour(this, extraction));
    }
}
