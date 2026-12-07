package br.edu.sma.candidate;

/** Publicado quando uma candidatura é aceita; o fluxo dos agentes começa após o commit. */
public record CandidateAppliedEvent(Integer candidateId) {}
