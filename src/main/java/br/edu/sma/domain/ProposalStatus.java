package br.edu.sma.domain;

/**
 * PENDENTE: aguardando o candidato (os horários ficam reservados).
 * RESPONDIDA: o candidato respondeu pelo link (uso único) e o agente de agendamento ainda vai processar.
 * CONCLUIDA: o agente de agendamento processou a resposta.
 */
public enum ProposalStatus {
    PENDENTE, RESPONDIDA, CONCLUIDA, EXPIRADA, CANCELADA
}
