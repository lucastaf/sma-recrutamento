package br.edu.sma.analysis;

import br.edu.sma.analysis.TextMatchScorer.WeightedRequisite;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TextMatchScorerTest {
    private final TextMatchScorer scorer = new TextMatchScorer();

    @Test
    void ignoresCaseAndAccents() {
        var result = scorer.score("Experiência com GESTÃO de projetos e Comunicação",
                List.of(new WeightedRequisite("gestao", 50), new WeightedRequisite("comunicacao", 50)));

        assertThat(result.score()).isEqualTo(100.0);
        assertThat(result.matchedRequisites()).containsExactly("gestao", "comunicacao");
    }

    @Test
    void weightsFoundRequisitesOverTotalWeight() {
        var result = scorer.score("Java, Spring Boot e PostgreSQL",
                List.of(new WeightedRequisite("Java", 50), new WeightedRequisite("Spring Boot", 30),
                        new WeightedRequisite("Kubernetes", 20)));

        assertThat(result.score()).isEqualTo(80.0);
    }

    @Test
    void matchesWholeTermsOnly() {
        var result = scorer.score("JavaScript e TypeScript", List.of(new WeightedRequisite("Java", 100)));

        assertThat(result.score()).isZero();
    }

    @Test
    void zeroWeightRequisiteDoesNotCount() {
        var result = scorer.score("Python", List.of(new WeightedRequisite("Python", 0),
                new WeightedRequisite("Go", 10)));

        assertThat(result.score()).isZero();
    }

    @Test
    void rejectsZeroTotalWeight() {
        assertThatThrownBy(() -> scorer.score("x", List.of(new WeightedRequisite("x", 0))))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
