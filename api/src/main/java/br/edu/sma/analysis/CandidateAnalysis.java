package br.edu.sma.analysis;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;

/** Resultado da análise: os três scores, o final (média aritmética) e o mínimo da vaga usado na decisão. */
@Entity
@Table(name = "candidate_analyses")
public class CandidateAnalysis {
    @Id
    @Column(name = "candidate_id")
    private Integer candidateId;

    @Column(name = "text_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal textScore;

    @Column(name = "llm_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal llmScore;

    @Column(name = "embedding_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal embeddingScore;

    @Column(name = "final_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal finalScore;

    @Column(name = "min_score", nullable = false)
    private int minScore;

    @Column(name = "llm_rationale", columnDefinition = "text")
    private String llmRationale;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "matched_requisites", nullable = false, columnDefinition = "text[]")
    private String[] matchedRequisites;

    @Column(name = "analyzed_at", nullable = false)
    private Instant analyzedAt;

    protected CandidateAnalysis() {
    }

    public CandidateAnalysis(Integer candidateId, Scores scores, int minScore, String llmRationale,
                             List<String> matchedRequisites, Instant analyzedAt) {
        this.candidateId = candidateId;
        this.textScore = round(scores.text());
        this.llmScore = round(scores.llm());
        this.embeddingScore = round(scores.embedding());
        this.finalScore = round(scores.average());
        this.minScore = minScore;
        this.llmRationale = llmRationale;
        this.matchedRequisites = matchedRequisites.toArray(String[]::new);
        this.analyzedAt = analyzedAt;
    }

    /** Aprovado quando o score final é estritamente maior que o mínimo. */
    public boolean isApproved() {
        return finalScore.doubleValue() > minScore;
    }

    private static BigDecimal round(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
    }

    public Integer getCandidateId() { return candidateId; }
    public BigDecimal getTextScore() { return textScore; }
    public BigDecimal getLlmScore() { return llmScore; }
    public BigDecimal getEmbeddingScore() { return embeddingScore; }
    public BigDecimal getFinalScore() { return finalScore; }
    public int getMinScore() { return minScore; }
    public String getLlmRationale() { return llmRationale; }
    public List<String> getMatchedRequisites() { return List.of(matchedRequisites); }
    public Instant getAnalyzedAt() { return analyzedAt; }
}
