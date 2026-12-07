package br.edu.sma.config;

import br.edu.sma.agents.CandidateCommunicationAgent;
import br.edu.sma.agents.InterviewSchedulingAgent;
import br.edu.sma.agents.ResumeAnalysisAgent;
import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.Runtime;
import jade.wrapper.AgentContainer;
import jade.wrapper.StaleProxyException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "sma.jade.enabled", havingValue = "true", matchIfMissing = true)
public class JadeAgentRuntime {
    private AgentContainer container;

    @EventListener(ApplicationReadyEvent.class)
    public void startAgents() throws StaleProxyException {
        Runtime jadeRuntime = Runtime.instance();
        Profile profile = new ProfileImpl();
        profile.setParameter(Profile.GUI, "false");
        profile.setParameter(Profile.MAIN, "true");
        container = jadeRuntime.createMainContainer(profile);

        container.createNewAgent("resume", ResumeAnalysisAgent.class.getName(), null).start();
        container.createNewAgent("scheduling", InterviewSchedulingAgent.class.getName(), null).start();
        container.createNewAgent("communication", CandidateCommunicationAgent.class.getName(), null).start();
    }

    @EventListener(ContextClosedEvent.class)
    public void stopAgents() {
        if (container != null) {
            try {
                container.kill();
            } catch (StaleProxyException exception) {
                throw new IllegalStateException("Não foi possível encerrar o container JADE.", exception);
            } finally {
                Runtime.instance().shutDown();
            }
        }
    }
}
