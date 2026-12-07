package br.edu.sma.jade;

import java.awt.GraphicsEnvironment;
import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;

import br.edu.sma.agents.AgentRole;
import br.edu.sma.agents.CandidateCommunicationAgent;
import br.edu.sma.agents.HrPortalAgent;
import br.edu.sma.agents.InterviewSchedulingAgent;
import br.edu.sma.agents.ResumeAnalysisAgent;
import br.edu.sma.config.SmaProperties;
import br.edu.sma.persistence.SchemaMigrator;
import br.edu.sma.service.AnalysisService;
import br.edu.sma.service.ApplicationService;
import br.edu.sma.service.NotificationService;
import br.edu.sma.service.SchedulingService;
import br.edu.sma.service.analysis.IResumeAnalyzer;
import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.Runtime;
import jade.wrapper.AgentContainer;
import jade.wrapper.AgentController;

/** Sobe o container principal do JADE e os 4 agentes junto com a aplicação, e os encerra no shutdown. */
@Component
public class JadePlatform implements SmartLifecycle {
    private static final Logger log = LoggerFactory.getLogger(JadePlatform.class);

    private final SmaProperties properties;
    private final PortalGateway gateway;
    private final AgentContext.AgentServices services;
    private AgentContainer container;
    private volatile boolean running;

    public JadePlatform(SmaProperties properties, PortalGateway gateway, SchemaMigrator schemaJaMigrado,
                        ApplicationService applications, AnalysisService analysis, SchedulingService scheduling,
                        NotificationService notifications, IResumeAnalyzer analyzer) {
        this.properties = properties;
        this.gateway = gateway;
        this.services = new AgentContext.AgentServices(applications, analysis, scheduling, notifications, analyzer);
    }

    @Override
    public void start() {
        running = true;
        if (!properties.jade().enabled()) {
            log.info("JADE desabilitado (sma.jade.enabled=false)");
            return;
        }
        AgentContext.init(services);

        Runtime runtime = Runtime.instance();
        runtime.setCloseVM(false);
        Profile profile = new ProfileImpl();
        boolean gui = properties.jade().gui() && !GraphicsEnvironment.isHeadless();
        profile.setParameter(Profile.GUI, String.valueOf(gui));
        // Arquivos gerados pelo JADE (APDescription.txt, MTPs-*.txt) vão para a pasta de dados.
        profile.setParameter(Profile.FILE_DIR, properties.dataPath().toAbsolutePath() + File.separator);
        container = runtime.createMainContainer(profile);

        // O portal sobe por último: ao iniciar, ele retoma trabalho pendente e precisa dos outros no DF.
        Map<AgentRole, Class<?>> agentes = new LinkedHashMap<>();
        agentes.put(AgentRole.ANALISE, ResumeAnalysisAgent.class);
        agentes.put(AgentRole.AGENDAMENTO, InterviewSchedulingAgent.class);
        agentes.put(AgentRole.COMUNICACAO, CandidateCommunicationAgent.class);
        agentes.put(AgentRole.PORTAL, HrPortalAgent.class);
        try {
            for (var entry : agentes.entrySet()) {
                AgentController controller = container.createNewAgent(entry.getKey().localName(),
                    entry.getValue().getName(), null);
                controller.start();
                if (entry.getKey() == AgentRole.PORTAL) {
                    gateway.attach(controller);
                }
            }
        } catch (Exception e) {
            throw new IllegalStateException("Falha ao iniciar os agentes JADE", e);
        }
        log.info("Container JADE iniciado com 4 agentes (GUI: {})", gui ? "sim" : "não");
    }

    @Override
    public void stop() {
        gateway.detach();
        if (container != null) {
            try {
                container.kill();
            } catch (Exception e) {
                log.warn("Erro ao encerrar o container JADE: {}", e.getMessage());
            }
            container = null;
        }
        running = false;
    }

    @Override
    public boolean isRunning() {
        return running;
    }
}
