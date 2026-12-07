package br.edu.sma.behaviours.resume;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;
import br.edu.sma.communication.ConversationProtocol;

public class AnalyzeResumeBehaviour extends CyclicBehaviour {
    public AnalyzeResumeBehaviour(Agent agent) {
        super(agent);
    }

    @Override
    public void action() {
        MessageTemplate template = MessageTemplate.MatchConversationId(
            ConversationProtocol.RESUME_ANALYSIS
        );
        ACLMessage message = myAgent.receive(template);

        if (message == null) {
            block();
            return;
        }

        System.out.println("Currículo recebido: " + message.getContent());
        // TODO: chamar ResumeAnalysisService e responder ao remetente.
    }
}
