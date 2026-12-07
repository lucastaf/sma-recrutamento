package br.edu.sma.dto;

import java.time.LocalDateTime;

public record ScheduleItem(Integer id, LocalDateTime scheduleTime, boolean done, Integer candidateId,
                           String candidateName, Integer openingId, String openingTitle) {
}
