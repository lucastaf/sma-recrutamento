package br.edu.sma.domain;

import java.time.Instant;

public record ProposalSlot(long id, long proposalId, String entrevistadorId, Instant inicio, Instant fim, boolean recusado) {
    public TimeSlot toTimeSlot() {
        return new TimeSlot(entrevistadorId, inicio, fim);
    }
}
