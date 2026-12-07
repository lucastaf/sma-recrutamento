package br.edu.sma.agents;

import br.edu.sma.agents.analysis.ResumeAnalysisAgent;
import br.edu.sma.agents.communication.CandidateCommunicationAgent;
import br.edu.sma.agents.extraction.ResumeExtractionAgent;
import br.edu.sma.agents.messaging.Payloads.CandidateRef;
import br.edu.sma.agents.scheduling.InterviewSchedulingAgent;
import br.edu.sma.analysis.AnalysisService;
import br.edu.sma.candidate.CandidateAppliedEvent;
import br.edu.sma.config.SmaProperties;
import br.edu.sma.extraction.ResumeExtractionService;
import br.edu.sma.interview.SchedulingService;
import br.edu.sma.notification.NotificationService;
import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.Runtime;
import jade.wrapper.AgentContainer;
import jade.wrapper.AgentController;
import jade.wrapper.StaleProxyException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import java.io.File;

/**
 * Sobe o container principal do JADE junto com o Spring e é a única ponte entre a API e os agentes:
 * após o commit de uma candidatura, entrega o id ao agente de extração. Daí em diante tudo é ACL.
 */
@Component
@ConditionalOnProperty(name = "sma.jade.enabled", havingValue = "true", matchIfMissing = true)
public class JadePlatform {
    private static final Logger log = LoggerFactory.getLogger(JadePlatform.class);

    private final SmaProperties properties;
    private final ResumeExtractionService extraction;
    private final AnalysisService analysis;
    private final SchedulingService scheduling;
    private final NotificationService notifications;

    private AgentContainer container;
    private AgentController extractionAgent;

    public JadePlatform(SmaProperties properties, ResumeExtractionService extraction, AnalysisService analysis,
                        SchedulingService scheduling, NotificationService notifications) {
        this.properties = properties;
        this.extraction = extraction;
        this.analysis = analysis;
        this.scheduling = scheduling;
        this.notifications = notifications;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Order(0)
    public void start() throws StaleProxyException {
        Profile profile = new ProfileImpl();
        profile.setParameter(Profile.MAIN, "true");
        profile.setParameter(Profile.GUI, "false");
        profile.setParameter(Profile.LOCAL_HOST, "localhost");
        profile.setParameter(Profile.LOCAL_PORT, String.valueOf(properties.jade().port()));
        // Sem MTP HTTP: os agentes vivem no mesmo container e não precisam de transporte externo.
        profile.setParameter(Profile.NO_MTP, "true");
        // O JADE concatena o nome do arquivo direto no diretório, então ele precisa terminar com separador.
        String tmpDir = System.getProperty("java.io.tmpdir");
        profile.setParameter(Profile.FILE_DIR, tmpDir.endsWith(File.separator) ? tmpDir : tmpDir + File.separator);
        container = Runtime.instance().createMainContainer(profile);

        extractionAgent = startAgent(AgentNames.EXTRACTION, ResumeExtractionAgent.class, extraction);
        startAgent(AgentNames.ANALYSIS, ResumeAnalysisAgent.class, analysis);
        startAgent(AgentNames.SCHEDULING, InterviewSchedulingAgent.class, scheduling);
        startAgent(AgentNames.COMMUNICATION, CandidateCommunicationAgent.class, notifications);
        log.info("Container JADE iniciado com os agentes {}, {}, {} e {}", AgentNames.EXTRACTION,
                AgentNames.ANALYSIS, AgentNames.SCHEDULING, AgentNames.COMMUNICATION);
    }

    @TransactionalEventListener
    public void onCandidateApplied(CandidateAppliedEvent event) throws StaleProxyException {
        extractionAgent.putO2AObject(new CandidateRef(event.candidateId()), AgentController.ASYNC);
    }

    @EventListener(ContextClosedEvent.class)
    public void stop() {
        if (container == null) {
            return;
        }
        try {
            container.kill();
        } catch (StaleProxyException exception) {
            log.warn("Container JADE já estava encerrado", exception);
        } finally {
            Runtime.instance().shutDown();
            container = null;
        }
    }

    private AgentController startAgent(String name, Class<?> agentClass, Object dependency) throws StaleProxyException {
        AgentController agent = container.createNewAgent(name, agentClass.getName(), new Object[]{dependency});
        agent.start();
        return agent;
    }
}
