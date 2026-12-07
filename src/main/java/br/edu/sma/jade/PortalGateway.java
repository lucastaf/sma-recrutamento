package br.edu.sma.jade;

import org.springframework.stereotype.Component;

import br.edu.sma.web.WebEvent;
import jade.wrapper.AgentController;
import jade.wrapper.StaleProxyException;

/** Entrega eventos da API ao agente portal pelo canal O2A (object-to-agent) do JADE. */
@Component
public class PortalGateway {
    private volatile AgentController portal;

    void attach(AgentController controller) {
        this.portal = controller;
    }

    void detach() {
        this.portal = null;
    }

    public void send(WebEvent event) {
        AgentController controller = portal;
        if (controller == null) {
            throw new SmaUnavailableException("O sistema multiagente não está em execução.");
        }
        try {
            controller.putO2AObject(event, AgentController.ASYNC);
        } catch (StaleProxyException e) {
            throw new SmaUnavailableException("O agente portal não está disponível.");
        }
    }
}
