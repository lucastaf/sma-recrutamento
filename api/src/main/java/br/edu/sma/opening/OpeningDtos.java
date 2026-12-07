package br.edu.sma.opening;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;
import java.util.List;

/** Contratos HTTP de vagas (ver openapi.yaml). */
public final class OpeningDtos {
    private OpeningDtos() {
    }

    public record RequisiteInput(
            @NotBlank(message = "Informe o requisito.") @Size(max = 255) String text,
            @NotNull(message = "Informe o peso.") @Min(value = 0, message = "O peso mínimo é 0.")
            @Max(value = 100, message = "O peso máximo é 100.") Integer weight
    ) {}

    public record OpeningInput(
            @NotBlank(message = "Informe o título.") @Size(max = 255) String title,
            @NotBlank(message = "Informe a descrição.") String description,
            @NotNull(message = "Informe se a vaga está aberta.") Boolean open,
            @NotNull(message = "Informe o score mínimo.") @Min(value = 0, message = "O score mínimo é 0.")
            @Max(value = 100, message = "O score máximo é 100.") Integer minScore,
            @NotNull(message = "Informe o limite de entrevistas.")
            @Min(value = 1, message = "A vaga precisa de ao menos uma entrevista.") Integer maxInterviews,
            @NotEmpty(message = "Cadastre ao menos um requisito.") List<@NotNull @Valid RequisiteInput> requisites
    ) {}

    public record OpeningStatusInput(@NotNull(message = "Informe o status.") Boolean open) {}

    public record RequisiteView(Integer id, String text, int weight) {}

    public record OpeningSummary(
            Integer id, String title, boolean open, int minScore, int maxInterviews,
            long candidateCount, long interviewCount, OffsetDateTime createdAt
    ) {}

    public record OpeningDetail(
            Integer id, String title, String description, boolean open, int minScore, int maxInterviews,
            long candidateCount, long interviewCount, OffsetDateTime createdAt, List<RequisiteView> requisites
    ) {}
}
