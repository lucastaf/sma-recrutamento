package br.edu.sma.agents;

import jade.core.Agent;
import br.edu.sma.behaviours.scheduling.FindAvailabilityBehaviour;

public class InterviewSchedulingAgent extends Agent {
    @Override
    protected void setup() {
        System.out.println("Agente de agendamento iniciado: " + getAID().getName());
        addBehaviour(new FindAvailabilityBehaviour(this));
    }
}
