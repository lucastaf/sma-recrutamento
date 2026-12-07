package br.edu.sma.agents;

/**
 * Papéis do SMA. Cada agente registra seu tipo de serviço no DF (Páginas Amarelas) e os outros o
 * encontram por esse tipo, não pelo nome.
 */
public enum AgentRole {
    EXTRACAO("extracao-curriculos", "extracao"),
    ANALISE("analise-curriculos", "analise"),
    AGENDAMENTO("agendamento-entrevistas", "agendamento"),
    COMUNICACAO("comunicacao-candidatos", "comunicacao");

    private final String serviceType;
    private final String localName;

    AgentRole(String serviceType, String localName) {
        this.serviceType = serviceType;
        this.localName = localName;
    }

    public String serviceType() {
        return serviceType;
    }

    public String localName() {
        return localName;
    }
}
