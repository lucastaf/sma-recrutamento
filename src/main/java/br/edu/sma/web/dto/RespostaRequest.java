package br.edu.sma.web.dto;

/** horarioId nulo significa "nenhum dos horários serve". */
public record RespostaRequest(Long horarioId) {
}
