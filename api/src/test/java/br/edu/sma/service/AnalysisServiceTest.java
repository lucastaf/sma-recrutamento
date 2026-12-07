package br.edu.sma.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.edu.sma.communication.payload.AnalysisRequest;
import br.edu.sma.model.Analysis;
import br.edu.sma.repository.AnalysisRepository;
import br.edu.sma.repository.CandidateRepository;
import br.edu.sma.service.analysis.AnalysisInput;
import br.edu.sma.service.analysis.EmbeddingScoreModel;
import br.edu.sma.service.analysis.LlmScoreModel;
import br.edu.sma.service.analysis.ScoreException;
import br.edu.sma.service.analysis.ScoreResult;
import br.edu.sma.service.analysis.TextualScoreModel;
import br.edu.sma.support.SmaClock;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

class AnalysisServiceTest {
    private final TextualScoreModel textual = mock(TextualScoreModel.class);
    private final LlmScoreModel llm = mock(LlmScoreModel.class);
    private final EmbeddingScoreModel embeddings = mock(EmbeddingScoreModel.class);
    private final AnalysisRepository analyses = mock(AnalysisRepository.class);
    private AnalysisService service;

    @BeforeEach
    void setUp() {
        PlatformTransactionManager manager = mock(PlatformTransactionManager.class);
        when(manager.getTransaction(any())).thenReturn(mock(TransactionStatus.class));
        service = new AnalysisService(mock(CandidateRepository.class), analyses, textual, llm, embeddings,
                new TransactionTemplate(manager), new SmaClock());
    }

    private static AnalysisRequest request(int minScore) {
        return new AnalysisRequest(1, "texto", new AnalysisRequest.OpeningData("desc", minScore,
                List.of(new AnalysisRequest.RequisiteData("Java", 10))));
    }

    private void scores(double textualScore, double llmScore, double embeddingScore) throws ScoreException {
        when(textual.score(any(AnalysisInput.class))).thenReturn(new ScoreResult(textualScore));
        when(llm.score(any(AnalysisInput.class))).thenReturn(new ScoreResult(llmScore, "ok"));
        when(embeddings.score(any(AnalysisInput.class))).thenReturn(new ScoreResult(embeddingScore));
    }

    @Test
    void scoreFinalEAMediaAritmeticaDosTresEPersistido() throws Exception {
        scores(100, 60, 89.88);

        AnalysisService.Outcome outcome = service.analyze(request(50));

        assertThat(outcome.finalScore()).isEqualByComparingTo("83.29");
        ArgumentCaptor<Analysis> saved = ArgumentCaptor.forClass(Analysis.class);
        verify(analyses).save(saved.capture());
        assertThat(saved.getValue().getTextualScore()).isEqualByComparingTo("100");
        assertThat(saved.getValue().getLlmScore()).isEqualByComparingTo("60");
        assertThat(saved.getValue().getEmbeddingScore()).isEqualByComparingTo("89.88");
        assertThat(saved.getValue().getFinalScore()).isEqualByComparingTo("83.29");
        assertThat(saved.getValue().getLlmJustification()).isEqualTo("ok");
    }

    @Test
    void scoreIgualAoMinimoNaoAprova() throws Exception {
        scores(60, 60, 60);

        assertThat(service.analyze(request(60)).approved()).isFalse();
    }

    @Test
    void scoreMaiorQueOMinimoAprova() throws Exception {
        scores(60, 60, 61);

        AnalysisService.Outcome outcome = service.analyze(request(60));

        assertThat(outcome.finalScore()).isEqualByComparingTo("60.33");
        assertThat(outcome.approved()).isTrue();
    }

    @Test
    void falhaEmUmModeloNaoSalvaNemAprova() throws Exception {
        when(textual.score(any(AnalysisInput.class))).thenReturn(new ScoreResult(100));
        when(llm.score(any(AnalysisInput.class))).thenThrow(new ScoreException("ollama fora do ar"));

        assertThatThrownBy(() -> service.analyze(request(10))).isInstanceOf(ScoreException.class);
        verify(analyses, never()).save(any());
    }

    @Test
    void analiseJaExistenteNaoRecalcula() throws Exception {
        Analysis existing = new Analysis();
        existing.setFinalScore(new BigDecimal("75.00"));
        when(analyses.findById(1)).thenReturn(Optional.of(existing));

        AnalysisService.Outcome outcome = service.analyze(request(70));

        assertThat(outcome.approved()).isTrue();
        verify(llm, never()).score(any());
    }
}
