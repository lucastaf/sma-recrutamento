package br.edu.sma.domain;

import java.time.Instant;

/** Conjunto de horários propostos a um candidato, respondido por um link com token. */
public record Proposal(
    long id,
    long applicationId,
    String tokenHash,
    ProposalStatus status,
    Long slotEscolhidoId,
    Instant respondidaEm,
    Instant expiraEm,
    Instant criadoEm
) {
    public boolean expirada(Instant agora) {
        return status == ProposalStatus.PENDENTE && agora.isAfter(expiraEm);
    }
}
