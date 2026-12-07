package br.edu.sma.domain;

import java.time.Instant;

public record Interview(
    long id,
    long applicationId,
    Long proposalSlotId,
    String entrevistadorId,
    Instant inicio,
    Instant fim,
    InterviewStatus status,
    boolean lembreteEnviado,
    Instant criadoEm
) {
    public TimeSlot toTimeSlot() {
        return new TimeSlot(entrevistadorId, inicio, fim);
    }
}
