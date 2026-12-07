package br.edu.sma.agents;

import br.edu.sma.behaviours.communication.SendNotificationBehaviour;

/**
 * Agente de comunicação: envia por e-mail as notificações do processo ao candidato e registra cada envio.
 * Quando a notificação encerra o fluxo, conclui a candidatura.
 */
public class CandidateCommunicationAgent extends AbstractSmaAgent {

    @Override
    protected AgentRole role() {
        return AgentRole.COMUNICACAO;
    }

    @Override
    protected void configureBehaviours() {
        addThreadedBehaviour(new SendNotificationBehaviour(this));
    }
}
