package br.edu.sma.jade;

import br.edu.sma.service.AnalysisService;
import br.edu.sma.service.ExtractionService;
import br.edu.sma.service.NotificationService;
import br.edu.sma.service.RecoveryService;
import br.edu.sma.service.SchedulingService;

/**
 * Ponte entre o Spring e o JADE. O JADE cria os agentes por reflexão (sem injeção de dependência),
 * então o {@link br.edu.sma.config.JadeAgentRuntime} publica aqui os serviços antes de criar os agentes.
 */
public final class AgentContext {

    /** Serviços que os agentes usam para perceber e alterar o ambiente. */
    public record AgentServices(
            ExtractionService extraction,
            AnalysisService analysis,
            SchedulingService scheduling,
            NotificationService notifications,
            RecoveryService recovery) {
    }

    private static volatile AgentServices services;

    private AgentContext() {
    }

    public static void init(AgentServices value) {
        services = value;
    }

    public static AgentServices get() {
        AgentServices s = services;
        if (s == null) {
            throw new IllegalStateException("AgentContext não inicializado: os agentes devem ser criados pelo JadeAgentRuntime");
        }
        return s;
    }
}
