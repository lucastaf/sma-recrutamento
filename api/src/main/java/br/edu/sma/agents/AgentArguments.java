package br.edu.sma.agents;

import jade.core.Agent;

/** Os agentes recebem seus serviços Spring como argumentos de criação no container JADE. */
public final class AgentArguments {
    private AgentArguments() {
    }

    public static <T> T require(Agent agent, Class<T> type) {
        Object[] arguments = agent.getArguments();
        if (arguments != null) {
            for (Object argument : arguments) {
                if (type.isInstance(argument)) {
                    return type.cast(argument);
                }
            }
        }
        throw new IllegalStateException("Agente " + agent.getLocalName() + " criado sem " + type.getSimpleName());
    }
}
