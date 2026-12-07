package br.edu.sma.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateOpeningRequest(
        @NotBlank @Size(max = 255) String title,
        @NotBlank String description,
        @NotNull @Min(1) Integer maxSchedules,
        @NotNull @Min(0) @Max(100) Integer minScore,
        @NotNull Boolean open,
        List<@NotNull @Valid RequisiteInput> requisites
) {}
