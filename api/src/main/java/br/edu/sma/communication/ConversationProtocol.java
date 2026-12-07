package br.edu.sma.communication;

/** Identificadores compartilhados pelos protocolos ACL da aplicação. */
public final class ConversationProtocol {
    /** Extração → Análise: texto do currículo e dados da vaga. */
    public static final String RESUME_ANALYSIS = "resume-analysis";
    /** Análise → Agendamento: candidatura aprovada pela regra de score. */
    public static final String INTERVIEW_SCHEDULING = "interview-scheduling";
    /** Qualquer agente → Comunicação: pedido de e-mail ao candidato. */
    public static final String CANDIDATE_NOTIFICATION = "candidate-notification";
    public static final String ONTOLOGY = "sma-recrutamento";
    public static final String LANGUAGE = "application/json";

    private ConversationProtocol() {
    }
}
