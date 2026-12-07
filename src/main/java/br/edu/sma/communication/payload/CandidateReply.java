package br.edu.sma.communication.payload;

/** O candidato respondeu à proposta (o horário escolhido fica registrado no ambiente). */
public record CandidateReply(long proposalId) {
}
