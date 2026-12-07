package br.edu.sma.dto;

import java.time.LocalDateTime;

public record ScheduleSummary(Integer id, LocalDateTime scheduleTime, boolean done) {
}
