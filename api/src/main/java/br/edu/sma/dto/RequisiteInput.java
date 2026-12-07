package br.edu.sma.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RequisiteInput(
        @NotBlank @Size(max = 255) String text,
        @NotNull @Min(0) @Max(100) Integer weight
) {}
