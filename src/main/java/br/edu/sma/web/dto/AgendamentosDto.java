package br.edu.sma.web.dto;

import java.util.List;

/** Espelhado em frontend/src/api/types.ts (Agendamentos). */
public record AgendamentosDto(List<EntrevistaDto> entrevistas, List<PropostaDto> propostas) {
}
