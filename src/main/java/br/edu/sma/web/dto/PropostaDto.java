package br.edu.sma.web.dto;

import java.time.Instant;
import java.util.List;

/** Espelhado em frontend/src/api/types.ts (Proposta). */
public record PropostaDto(
    long id,
    long candidaturaId,
    String candidato,
    String vagaTitulo,
    String status,
    Instant expiraEm,
    Instant criadoEm,
    Instant respondidaEm,
    Long horarioEscolhidoId,
    List<HorarioDto> horarios
) {
}
