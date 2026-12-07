package br.edu.sma.communication.payload;

import java.time.LocalDateTime;

/** Resposta do agendamento: horário marcado ou o motivo da negativa. */
public record SchedulingReport(Integer candidateId, Integer scheduleId, LocalDateTime scheduleTime, String reason) {
}
