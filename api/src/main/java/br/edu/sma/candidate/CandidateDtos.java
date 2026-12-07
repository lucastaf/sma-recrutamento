package br.edu.sma.candidate;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

/** Contratos HTTP de candidaturas (ver openapi.yaml). */
public final class CandidateDtos {
    private CandidateDtos() {
    }

    public record ApplicationForm(
            @NotBlank(message = "Informe o nome.") @Size(max = 255, message = "Nome muito longo.") String name,
            @NotBlank(message = "Informe o email.") @Email(message = "Email inválido.")
            @Size(max = 255, message = "Email muito longo.") String email,
            @NotNull(message = "Anexe o currículo em PDF.") MultipartFile file
    ) {}

    public record CandidateSummary(
            Integer id, String name, String email, CandidateStatus status, CandidateOutcome outcome,
            CandidateStage stage, OffsetDateTime appliedAt, BigDecimal finalScore
    ) {}

    public record OpeningRef(Integer id, String title, int minScore) {}

    public record AnalysisView(
            BigDecimal textScore, BigDecimal llmScore, BigDecimal embeddingScore, BigDecimal finalScore,
            int minScore, String llmRationale, List<String> matchedRequisites, OffsetDateTime analyzedAt
    ) {}

    public record InterviewSlotView(Integer id, OffsetDateTime scheduledAt, OffsetDateTime endsAt, boolean done) {}

    public record NotificationView(
            Integer id, String type, String recipient, String subject, String content,
            OffsetDateTime sentAt, String error
    ) {}

    public record CandidateDetail(
            Integer id, String name, String email, CandidateStatus status, CandidateOutcome outcome,
            CandidateStage stage, OffsetDateTime appliedAt, BigDecimal finalScore, OpeningRef opening, String resumeText,
            AnalysisView analysis, InterviewSlotView interview, List<NotificationView> notifications
    ) {}
}
