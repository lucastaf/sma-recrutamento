package br.edu.sma.candidate;

import br.edu.sma.analysis.CandidateAnalysis;
import br.edu.sma.analysis.Scores;
import br.edu.sma.interview.Interview;
import br.edu.sma.opening.Opening;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CandidateOutcomeTest {
    private final Opening opening = new Opening("Dev", "Vaga", 70, 2, true);

    private Candidate candidate(boolean concluded, String text) {
        Candidate candidate = new Candidate(opening, "Ana", "ana@example.com", Instant.EPOCH);
        candidate.recordResumeText(text);
        if (concluded) {
            candidate.conclude();
        }
        return candidate;
    }

    private static CandidateAnalysis analysis(double score) {
        return new CandidateAnalysis(1, new Scores(score, score, score), 70, null, List.of(), Instant.EPOCH);
    }

    @Test
    void derivesEachOutcome() {
        assertThat(CandidateOutcome.of(candidate(false, null), null, null)).isEqualTo(CandidateOutcome.PROCESSING);
        assertThat(CandidateOutcome.of(candidate(true, null), null, null))
                .isEqualTo(CandidateOutcome.EXTRACTION_FAILED);
        assertThat(CandidateOutcome.of(candidate(true, "texto"), null, null))
                .isEqualTo(CandidateOutcome.ANALYSIS_FAILED);
        assertThat(CandidateOutcome.of(candidate(true, "texto"), analysis(70), null))
                .isEqualTo(CandidateOutcome.NOT_ADVANCED);
        assertThat(CandidateOutcome.of(candidate(true, "texto"), analysis(90), null))
                .isEqualTo(CandidateOutcome.INTERVIEW_LIMIT_REACHED);

        Candidate scheduled = candidate(true, "texto");
        assertThat(CandidateOutcome.of(scheduled, analysis(90), new Interview(scheduled, Instant.EPOCH)))
                .isEqualTo(CandidateOutcome.INTERVIEW_SCHEDULED);
    }
}
