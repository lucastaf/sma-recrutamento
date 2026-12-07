package br.edu.sma.analysis;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LlmResumeScorerTest {
    private final LlmResumeScorer scorer = new LlmResumeScorer(null, new ObjectMapper());

    @Test
    void parsesJsonEvenWithSurroundingText() {
        var result = scorer.parse("```json\n{\"score\": 82, \"justificativa\": \"Boa aderência.\"}\n```");

        assertThat(result.score()).isEqualTo(82.0);
        assertThat(result.rationale()).isEqualTo("Boa aderência.");
    }

    @Test
    void rejectsMissingOrInvalidScore() {
        assertThatThrownBy(() -> scorer.parse("sem json")).isInstanceOf(AnalysisException.class);
        assertThatThrownBy(() -> scorer.parse("{\"score\": \"alto\"}")).isInstanceOf(AnalysisException.class);
        assertThatThrownBy(() -> scorer.parse("{\"score\": 140}")).isInstanceOf(AnalysisException.class);
    }
}
