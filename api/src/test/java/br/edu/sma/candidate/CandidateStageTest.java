package br.edu.sma.candidate;

import br.edu.sma.analysis.CandidateAnalysis;
import br.edu.sma.analysis.Scores;
import br.edu.sma.interview.Interview;
import br.edu.sma.opening.Opening;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CandidateStageTest {
    private final Opening opening = new Opening("Dev", "Vaga", 70, 2, true);

    private Candidate inProgress(String text) {
        Candidate candidate = new Candidate(opening, "Ana", "ana@example.com", Instant.EPOCH);
        candidate.recordResumeText(text);
        return candidate;
    }

    private static CandidateAnalysis analysis(double score) {
        return new CandidateAnalysis(1, new Scores(score, score, score), 70, null, List.of(), Instant.EPOCH);
    }

    @Test
    void followsTheTrailEachAgentLeaves() {
        assertThat(CandidateStage.of(inProgress(null), null, null)).isEqualTo(CandidateStage.EXTRACTION);
        assertThat(CandidateStage.of(inProgress("texto"), null, null)).isEqualTo(CandidateStage.ANALYSIS);
        assertThat(CandidateStage.of(inProgress("texto"), analysis(90), null)).isEqualTo(CandidateStage.SCHEDULING);
        assertThat(CandidateStage.of(inProgress("texto"), analysis(70), null))
                .isEqualTo(CandidateStage.COMMUNICATION);

        Candidate scheduled = inProgress("texto");
        assertThat(CandidateStage.of(scheduled, analysis(90), new Interview(scheduled, Instant.EPOCH)))
                .isEqualTo(CandidateStage.COMMUNICATION);
    }

    @Test
    void isDoneOnceConcluded() {
        Candidate concluded = inProgress(null);
        concluded.conclude();
        assertThat(CandidateStage.of(concluded, null, null)).isEqualTo(CandidateStage.DONE);
    }
}
