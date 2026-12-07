package br.edu.sma.web.dto;

import java.time.Instant;

/** Espelhado em frontend/src/api/types.ts (Entrevista). */
public record EntrevistaDto(
    long id,
    long candidaturaId,
    String candidato,
    String vagaTitulo,
    String entrevistador,
    Instant inicio,
    Instant fim,
    String status,
    boolean lembreteEnviado
) {
}
