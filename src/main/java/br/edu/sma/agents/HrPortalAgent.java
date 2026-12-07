package br.edu.sma.agents;

import br.edu.sma.behaviours.portal.AgentFeedbackBehaviour;
import br.edu.sma.behaviours.portal.RecoverPendingWorkBehaviour;
import br.edu.sma.behaviours.portal.WebEventBehaviour;

/**
 * Agente portal (RH): porta de entrada do mundo externo no SMA.
 * Recebe eventos da API por O2A e os transforma em mensagens ACL para os agentes responsáveis.
 */
public class HrPortalAgent extends AbstractSmaAgent {

    @Override
    protected AgentRole role() {
        return AgentRole.PORTAL;
    }

    @Override
    protected void configureBehaviours() {
        setEnabledO2ACommunication(true, 0);
        addBehaviour(new WebEventBehaviour(this));
        addBehaviour(new AgentFeedbackBehaviour(this));
        addBehaviour(new RecoverPendingWorkBehaviour(this));
    }
}
