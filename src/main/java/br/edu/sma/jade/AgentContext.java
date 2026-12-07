package br.edu.sma.jade;

import br.edu.sma.service.AnalysisService;
import br.edu.sma.service.ApplicationService;
import br.edu.sma.service.NotificationService;
import br.edu.sma.service.SchedulingService;
import br.edu.sma.service.analysis.IResumeAnalyzer;

/**
 * Ponte entre o Spring e o JADE. O JADE cria os agentes por reflexão (sem injeção de dependência),
 * então o {@link JadePlatform} publica aqui os serviços antes de criar os agentes.
 * É o único ponto estático do projeto.
 */
public final class AgentContext {

    /** Serviços que os agentes usam para perceber e alterar o ambiente. */
    public record AgentServices(
        ApplicationService applications,
        AnalysisService analysis,
        SchedulingService scheduling,
        NotificationService notifications,
        IResumeAnalyzer analyzer
    ) {
    }

    private static volatile AgentServices services;

    private AgentContext() {
    }

    static void init(AgentServices value) {
        services = value;
    }

    public static AgentServices get() {
        AgentServices s = services;
        if (s == null) {
            throw new IllegalStateException("AgentContext não inicializado: os agentes devem ser criados pelo JadePlatform");
        }
        return s;
    }
}
