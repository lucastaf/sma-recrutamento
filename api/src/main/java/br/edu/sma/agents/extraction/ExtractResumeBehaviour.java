package br.edu.sma.agents.extraction;

import br.edu.sma.agents.AgentNames;
import br.edu.sma.agents.messaging.AclMessages;
import br.edu.sma.agents.messaging.Conversations;
import br.edu.sma.agents.messaging.Payloads.CandidateRef;
import br.edu.sma.extraction.ResumeExtractionService;
import br.edu.sma.notification.NotificationType;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

class ExtractResumeBehaviour extends CyclicBehaviour {
    private static final Logger log = LoggerFactory.getLogger(ExtractResumeBehaviour.class);

    private final ResumeExtractionService extraction;

    ExtractResumeBehaviour(Agent agent, ResumeExtractionService extraction) {
        super(agent);
        this.extraction = extraction;
    }

    @Override
    public void action() {
        Object next = myAgent.getO2AObject();
        if (!(next instanceof CandidateRef candidate)) {
            block();
            return;
        }
        int candidateId = candidate.candidateId();
        try {
            extraction.extractAndStore(candidateId);
            log.info("Texto do currículo {} extraído; enviando para análise", candidateId);
            myAgent.send(AclMessages.to(AgentNames.ANALYSIS, ACLMessage.INFORM, Conversations.RESUME_ANALYSIS,
                    candidate));
        } catch (RuntimeException exception) {
            log.warn("Extração do currículo {} falhou: {}", candidateId, exception.getMessage());
            myAgent.send(AclMessages.notification(candidateId, NotificationType.EXTRACTION_FAILED));
        }
    }
}
