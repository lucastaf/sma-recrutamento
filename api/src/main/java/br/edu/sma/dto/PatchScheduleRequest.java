package br.edu.sma.dto;

import jakarta.validation.constraints.NotNull;

public record PatchScheduleRequest(@NotNull Boolean done) {
}
