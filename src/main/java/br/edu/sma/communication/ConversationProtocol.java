package br.edu.sma.communication;

/** Identificadores das conversas (protocolos ACL) entre os agentes. Ver tabela em docs/SMA.md. */
public final class ConversationProtocol {
    /** portal → análise: REQUEST; análise → portal: INFORM | FAILURE. */
    public static final String RESUME_ANALYSIS = "resume-analysis";
    /** portal → agendamento: REQUEST (AGENDAR, REAGENDAR, CANCELAR, REPROPOR); resposta INFORM | FAILURE. */
    public static final String INTERVIEW_SCHEDULING = "interview-scheduling";
    /** qualquer agente → comunicação: REQUEST de e-mail; resposta INFORM | FAILURE. */
    public static final String CANDIDATE_NOTIFICATION = "candidate-notification";
    /** portal → comunicação: INFORM; comunicação → agendamento: PROPOSE; agendamento → comunicação: ACCEPT/REJECT_PROPOSAL. */
    public static final String CANDIDATE_REPLY = "candidate-reply";

    public static final String ONTOLOGY = "sma-recrutamento";
    public static final String LANGUAGE = "application/json";

    private ConversationProtocol() {
    }
}
