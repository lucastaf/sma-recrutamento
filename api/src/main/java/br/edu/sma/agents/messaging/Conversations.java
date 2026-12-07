package br.edu.sma.agents.messaging;

/** Identificadores ({@code conversationId}) dos protocolos ACL trocados entre os agentes. */
public final class Conversations {
    /** extraction -> analysis (INFORM): texto extraído e persistido, pode analisar. */
    public static final String RESUME_ANALYSIS = "resume-analysis";
    /** analysis -> scheduling (REQUEST) e resposta (INFORM agendada / REFUSE limite atingido). */
    public static final String INTERVIEW_SCHEDULING = "interview-scheduling";
    /** qualquer agente -> communication (INFORM): enviar email ao candidato. */
    public static final String CANDIDATE_NOTIFICATION = "candidate-notification";

    private Conversations() {
    }
}
