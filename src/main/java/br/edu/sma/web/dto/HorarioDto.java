package br.edu.sma.web.dto;

import java.time.Instant;

/** Espelhado em frontend/src/api/types.ts (Horario). */
public record HorarioDto(long id, String entrevistador, Instant inicio, Instant fim, boolean recusado) {
}
