package br.edu.sma.web.dto;

import java.time.Instant;
import java.util.List;

/** Espelhado em frontend/src/api/types.ts (RespostaInfo). Só o necessário para o candidato. */
public record RespostaInfoDto(String candidato, String vagaTitulo, Instant expiraEm, List<HorarioDto> horarios) {
}
