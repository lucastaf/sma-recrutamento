package br.edu.sma.communication.payload;

import java.math.BigDecimal;

/** Análise → Agendamento: candidatura cujo score final superou o mínimo da vaga. */
public record SchedulingRequest(Integer candidateId, BigDecimal finalScore) {
}
