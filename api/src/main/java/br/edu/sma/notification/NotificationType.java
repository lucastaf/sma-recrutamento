package br.edu.sma.notification;

/** Tipos de email do processo. Os terminais encerram a candidatura (status concluído). */
public enum NotificationType {
    EXTRACTION_FAILED(true),
    ANALYSIS_FAILED(true),
    NOT_ADVANCED(true),
    INVITED(false),
    INTERVIEW_SCHEDULED(true),
    INTERVIEW_LIMIT_REACHED(true);

    private final boolean concludesProcess;

    NotificationType(boolean concludesProcess) {
        this.concludesProcess = concludesProcess;
    }

    public boolean concludesProcess() {
        return concludesProcess;
    }
}
