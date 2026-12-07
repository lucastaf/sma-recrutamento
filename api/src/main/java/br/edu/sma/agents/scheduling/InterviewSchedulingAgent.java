package br.edu.sma.agents.scheduling;

import br.edu.sma.agents.AgentArguments;
import br.edu.sma.interview.SchedulingService;
import jade.core.Agent;

/** Agente de agendamento: atende pedidos de entrevista das candidaturas aprovadas pela análise. */
public class InterviewSchedulingAgent extends Agent {
    @Override
    protected void setup() {
        SchedulingService scheduling = AgentArguments.require(this, SchedulingService.class);
        addBehaviour(new ScheduleInterviewBehaviour(this, scheduling));
    }
}
