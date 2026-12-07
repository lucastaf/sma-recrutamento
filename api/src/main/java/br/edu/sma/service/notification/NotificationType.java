package br.edu.sma.service.notification;

public enum NotificationType {
    /** Score final não superou o mínimo da vaga. */
    NAO_AVANCOU,
    /** Candidato aprovado na análise; a entrevista está sendo agendada. */
    CONVITE,
    ENTREVISTA_MARCADA,
    /** Candidato aprovado, mas a vaga já atingiu o limite de entrevistas. */
    LIMITE_ATINGIDO,
    /** O PDF enviado não pôde ser lido (inválido, protegido ou sem texto). */
    CURRICULO_INVALIDO
}
