package br.edu.sma.interview;

import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;

public final class InterviewDtos {
    private InterviewDtos() {
    }

    public record InterviewDoneInput(@NotNull(message = "Informe se a entrevista foi realizada.") Boolean done) {}

    public record CandidateRef(Integer id, String name, String email) {}

    public record OpeningRef(Integer id, String title) {}

    public record InterviewView(
            Integer id, OffsetDateTime scheduledAt, OffsetDateTime endsAt, boolean done,
            CandidateRef candidate, OpeningRef opening
    ) {}
}
