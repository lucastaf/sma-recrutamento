package br.edu.sma.behaviours.resume;

import br.edu.sma.communication.MessageFactory;
import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.OneShotBehaviour;

/** Envia um pedido de disponibilidade de demonstração ao agente de agendamento. */
public class RequestInterviewAvailabilityBehaviour extends OneShotBehaviour {
    public RequestInterviewAvailabilityBehaviour(Agent agent) {
        super(agent);
    }

    @Override
    public void action() {
        var request = MessageFactory.interviewRequest(
            new AID("scheduling", AID.ISLOCALNAME),
            "candidate=demo-candidate; vacancy=software-engineer"
        );
        myAgent.send(request);
        System.out.println("Pedido de disponibilidade enviado ao agente scheduling.");
    }
}
