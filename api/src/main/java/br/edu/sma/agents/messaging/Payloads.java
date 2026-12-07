package br.edu.sma.agents.messaging;

import br.edu.sma.notification.NotificationType;

/** Conteúdos das mensagens ACL, serializados em JSON. Só identificadores: o estado vive no banco. */
public final class Payloads {
    private Payloads() {
    }

    public record CandidateRef(int candidateId) {}

    public record NotificationRequest(int candidateId, NotificationType type) {}

    public record SchedulingOutcome(int candidateId, Integer interviewId, String scheduledAt) {}
}
