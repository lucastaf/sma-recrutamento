package br.edu.sma.config;

import br.edu.sma.agents.AgentRole;
import br.edu.sma.agents.CandidateCommunicationAgent;
import br.edu.sma.agents.InterviewSchedulingAgent;
import br.edu.sma.agents.ResumeAnalysisAgent;
import br.edu.sma.agents.ResumeExtractionAgent;
import br.edu.sma.jade.AgentContext;
import br.edu.sma.jade.ExtractionGateway;
import br.edu.sma.service.AnalysisService;
import br.edu.sma.service.ExtractionService;
import br.edu.sma.service.NotificationService;
import br.edu.sma.service.RecoveryService;
import br.edu.sma.service.SchedulingService;
import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.Runtime;
import jade.wrapper.AgentContainer;
import jade.wrapper.AgentController;
import jade.wrapper.StaleProxyException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.awt.GraphicsEnvironment;
import java.io.File;

/** Sobe o container JADE junto com a API e cria os quatro agentes. */
@Component
@ConditionalOnProperty(name = "sma.jade.enabled", havingValue = "true", matchIfMissing = true)
public class JadeAgentRuntime {
    private static final Logger log = LoggerFactory.getLogger(JadeAgentRuntime.class);

    private final AgentContext.AgentServices services;
    private final ExtractionGateway gateway;
    private final boolean gui;
    private AgentContainer container;

    public JadeAgentRuntime(ExtractionService extraction, AnalysisService analysis, SchedulingService scheduling,
                            NotificationService notifications, RecoveryService recovery, ExtractionGateway gateway,
                            @Value("${sma.jade.gui:false}") boolean gui) {
        this.services = new AgentContext.AgentServices(extraction, analysis, scheduling, notifications, recovery);
        this.gateway = gateway;
        this.gui = gui;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void startAgents() throws StaleProxyException {
        AgentContext.init(services);

        Profile profile = new ProfileImpl();
        boolean showGui = gui && !GraphicsEnvironment.isHeadless();
        profile.setParameter(Profile.GUI, String.valueOf(showGui));
        profile.setParameter(Profile.MAIN, "true");
        // Arquivos de descrição da plataforma (APDescription etc.) fora da pasta do projeto.
        File dir = new File(System.getProperty("java.io.tmpdir"), "sma-jade");
        if (dir.isDirectory() || dir.mkdirs()) {
            profile.setParameter(Profile.FILE_DIR, dir.getAbsolutePath() + File.separator);
        }
        container = Runtime.instance().createMainContainer(profile);

        // Os agentes que recebem pedidos entram antes de quem os envia (a extração retoma pendências ao iniciar).
        container.createNewAgent(AgentRole.COMUNICACAO.localName(), CandidateCommunicationAgent.class.getName(), null).start();
        container.createNewAgent(AgentRole.AGENDAMENTO.localName(), InterviewSchedulingAgent.class.getName(), null).start();
        container.createNewAgent(AgentRole.ANALISE.localName(), ResumeAnalysisAgent.class.getName(), null).start();
        AgentController extraction = container.createNewAgent(
                AgentRole.EXTRACAO.localName(), ResumeExtractionAgent.class.getName(), null);
        extraction.start();
        gateway.attach(extraction);
        log.info("Container JADE iniciado com 4 agentes (GUI: {})", showGui ? "sim" : "não");
    }

    @EventListener(ContextClosedEvent.class)
    public void stopAgents() {
        gateway.detach();
        if (container != null) {
            try {
                container.kill();
            } catch (StaleProxyException exception) {
                log.warn("Não foi possível encerrar o container JADE: {}", exception.getMessage());
            } finally {
                Runtime.instance().shutDown();
            }
        }
    }
}
