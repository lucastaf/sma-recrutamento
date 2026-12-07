package br.edu.sma.communication.payload;

import br.edu.sma.domain.MessageType;

/** Pedido de e-mail. O token só vem em CONVITE/REAGENDAMENTO, para montar o link de resposta. */
public record NotificationRequest(MessageType tipo, long applicationId, Long proposalId, String token, Long interviewId) {

    public static NotificationRequest simples(MessageType tipo, long applicationId) {
        return new NotificationRequest(tipo, applicationId, null, null, null);
    }

    public static NotificationRequest proposta(MessageType tipo, long applicationId, long proposalId, String token) {
        return new NotificationRequest(tipo, applicationId, proposalId, token, null);
    }

    public static NotificationRequest entrevista(MessageType tipo, long applicationId, long interviewId) {
        return new NotificationRequest(tipo, applicationId, null, null, interviewId);
    }
}
