package br.edu.sma.service;

import br.edu.sma.communication.payload.AnalysisRequest;
import br.edu.sma.exception.ResourceNotFoundException;
import br.edu.sma.model.Analysis;
import br.edu.sma.model.Candidate;
import br.edu.sma.model.Requisite;
import br.edu.sma.repository.AnalysisRepository;
import br.edu.sma.repository.CandidateRepository;
import br.edu.sma.service.analysis.AnalysisInput;
import br.edu.sma.service.analysis.EmbeddingScoreModel;
import br.edu.sma.service.analysis.LlmScoreModel;
import br.edu.sma.service.analysis.ScoreException;
import br.edu.sma.service.analysis.ScoreResult;
import br.edu.sma.service.analysis.TextualScoreModel;
import br.edu.sma.support.SmaClock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Calcula os três scores (textual, LLM, embeddings), a média aritmética e persiste o resultado.
 * Os modelos lentos rodam fora de transação; só o resultado final é gravado.
 */
@Service
public class AnalysisService {
    /** Resultado persistido e a decisão pela regra {@code final > minScore}. */
    public record Outcome(Integer candidateId, BigDecimal finalScore, boolean approved) {
    }

    private final CandidateRepository candidates;
    private final AnalysisRepository analyses;
    private final TextualScoreModel textual;
    private final LlmScoreModel llm;
    private final EmbeddingScoreModel embeddings;
    private final TransactionTemplate tx;
    private final SmaClock clock;

    public AnalysisService(CandidateRepository candidates, AnalysisRepository analyses, TextualScoreModel textual,
                           LlmScoreModel llm, EmbeddingScoreModel embeddings, TransactionTemplate tx, SmaClock clock) {
        this.candidates = candidates;
        this.analyses = analyses;
        this.textual = textual;
        this.llm = llm;
        this.embeddings = embeddings;
        this.tx = tx;
        this.clock = clock;
    }

    /** Monta o pedido de análise (texto + vaga) a partir do que está persistido. */
    @Transactional(readOnly = true)
    public AnalysisRequest buildRequest(Integer candidateId, String curriculumText) {
        Candidate candidate = candidates.findById(candidateId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidatura não encontrada: " + candidateId));
        var opening = candidate.getOpening();
        var requisites = opening.getRequisites().stream()
                .map(r -> new AnalysisRequest.RequisiteData(r.getText(), r.getWeight()))
                .toList();
        return new AnalysisRequest(candidateId, curriculumText,
                new AnalysisRequest.OpeningData(opening.getDescription(), opening.getMinScore(), requisites));
    }

    /** Analisa e persiste. Se algum modelo falhar, lança {@link ScoreException} e nada é salvo. */
    public Outcome analyze(AnalysisRequest request) throws ScoreException {
        Integer candidateId = request.candidateId();
        int minScore = request.opening().minScore();
        Analysis existing = analyses.findById(candidateId).orElse(null);
        if (existing != null) {
            return outcome(existing.getFinalScore(), candidateId, minScore);
        }

        AnalysisInput input = new AnalysisInput(request.curriculumText(), request.opening().description(),
                request.opening().requisites().stream()
                        .map(r -> new AnalysisInput.RequisiteData(r.text(), r.weight())).toList());
        ScoreResult textualScore = textual.score(input);
        ScoreResult llmScore = llm.score(input);
        ScoreResult embeddingScore = embeddings.score(input);
        BigDecimal finalScore = round(
                (textualScore.score() + llmScore.score() + embeddingScore.score()) / 3.0);

        Analysis analysis = new Analysis();
        analysis.setCandidateId(candidateId);
        analysis.setTextualScore(round(textualScore.score()));
        analysis.setLlmScore(round(llmScore.score()));
        analysis.setEmbeddingScore(round(embeddingScore.score()));
        analysis.setFinalScore(finalScore);
        analysis.setLlmJustification(llmScore.justification());
        analysis.setCreatedAt(clock.now());
        tx.executeWithoutResult(status -> analyses.save(analysis));
        return outcome(finalScore, candidateId, minScore);
    }

    @Transactional(readOnly = true)
    public boolean hasAnalysis(Integer candidateId) {
        return analyses.existsById(candidateId);
    }

    static Outcome outcome(BigDecimal finalScore, Integer candidateId, int minScore) {
        return new Outcome(candidateId, finalScore, finalScore.compareTo(BigDecimal.valueOf(minScore)) > 0);
    }

    static BigDecimal round(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
    }
}
