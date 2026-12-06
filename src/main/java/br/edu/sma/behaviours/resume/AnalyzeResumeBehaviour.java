package br.edu.sma.behaviours.resume;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;

public class AnalyzeResumeBehaviour extends CyclicBehaviour {
    public AnalyzeResumeBehaviour(Agent agent) {
        super(agent);
    }

    @Override
    public void action() {
        ACLMessage message = myAgent.receive();

        if (message == null) {
            block();
            return;
        }

        System.out.println("Currículo recebido: " + message.getContent());
        // TODO: chamar ResumeAnalysisService e responder ao remetente.
    }
}
