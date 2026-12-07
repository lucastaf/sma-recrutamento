package br.edu.sma.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PatchOpeningRequest(
        @NotNull Integer id,
        @Size(min = 1, max = 255) String title,
        @Size(min = 1) String description,
        Boolean open
) {}
