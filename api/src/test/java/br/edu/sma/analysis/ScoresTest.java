package br.edu.sma.analysis;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

class ScoresTest {

    @Test
    void finalScoreIsArithmeticMean() {
        assertThat(new Scores(90, 60, 75).average()).isCloseTo(75.0, within(1e-9));
    }

    @Test
    void rejectsOutOfRangeScores() {
        assertThatThrownBy(() -> new Scores(101, 0, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Scores(0, Double.NaN, 0)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void approvalRequiresStrictlyGreaterThanMinimum() {
        var equal = new CandidateAnalysis(1, new Scores(70, 70, 70), 70, null, List.of(), Instant.EPOCH);
        var greater = new CandidateAnalysis(2, new Scores(70, 70, 70.1), 70, null, List.of(), Instant.EPOCH);

        assertThat(equal.isApproved()).isFalse();
        assertThat(greater.isApproved()).isTrue();
    }

    @Test
    void cosineIsNormalizedToZeroHundred() {
        assertThat(EmbeddingSimilarityScorer.normalize(-1)).isZero();
        assertThat(EmbeddingSimilarityScorer.normalize(0)).isEqualTo(50.0);
        assertThat(EmbeddingSimilarityScorer.normalize(1)).isEqualTo(100.0);
        assertThat(EmbeddingSimilarityScorer.normalize(1.0000001)).isEqualTo(100.0);
    }
}
