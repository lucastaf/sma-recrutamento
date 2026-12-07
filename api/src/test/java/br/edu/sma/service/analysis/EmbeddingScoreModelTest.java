package br.edu.sma.service.analysis;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.startsWith;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.output.Response;
import java.util.List;
import org.junit.jupiter.api.Test;

class EmbeddingScoreModelTest {
    private static final AnalysisInput INPUT = new AnalysisInput("meu currículo", "descrição da vaga",
            List.of(new AnalysisInput.RequisiteData("Java", 10)));

    private static EmbeddingScoreModel withVectors(float[] curriculum, float[] opening) {
        EmbeddingModel model = mock(EmbeddingModel.class);
        when(model.embed("meu currículo")).thenReturn(Response.from(Embedding.from(curriculum)));
        when(model.embed(startsWith("descrição da vaga"))).thenReturn(Response.from(Embedding.from(opening)));
        return new EmbeddingScoreModel(model);
    }

    @Test
    void cossenoUmViraCem() throws Exception {
        assertThat(withVectors(new float[] {1, 0}, new float[] {2, 0}).score(INPUT).score()).isEqualTo(100.0, org.assertj.core.data.Offset.offset(0.001));
    }

    @Test
    void cossenoZeroViraCinquenta() throws Exception {
        assertThat(withVectors(new float[] {1, 0}, new float[] {0, 1}).score(INPUT).score()).isEqualTo(50.0, org.assertj.core.data.Offset.offset(0.001));
    }

    @Test
    void cossenoMenosUmViraZero() throws Exception {
        assertThat(withVectors(new float[] {1, 0}, new float[] {-1, 0}).score(INPUT).score()).isEqualTo(0.0, org.assertj.core.data.Offset.offset(0.001));
    }

    @Test
    void normalizacaoCobreAFaixaTodaSemSairDe0a100() {
        assertThat(EmbeddingScoreModel.normalize(-1)).isZero();
        assertThat(EmbeddingScoreModel.normalize(0.5)).isEqualTo(75.0);
        assertThat(EmbeddingScoreModel.normalize(1.0000001)).isEqualTo(100.0);
    }

    @Test
    void falhaDoProvedorViraScoreException() {
        EmbeddingModel model = mock(EmbeddingModel.class);
        when(model.embed(org.mockito.ArgumentMatchers.anyString())).thenThrow(new RuntimeException("ollama fora do ar"));

        assertThatThrownBy(() -> new EmbeddingScoreModel(model).score(INPUT)).isInstanceOf(ScoreException.class);
    }
}
