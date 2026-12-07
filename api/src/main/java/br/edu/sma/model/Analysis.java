package br.edu.sma.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Resultado da análise de uma candidatura. A existência da linha indica que a análise foi concluída. */
@Entity
@Table(name = "analyses")
public class Analysis {
    @Id
    @Column(name = "candidate_id")
    private Integer candidateId;

    @Column(name = "textual_score", nullable = false)
    private BigDecimal textualScore;

    @Column(name = "llm_score", nullable = false)
    private BigDecimal llmScore;

    @Column(name = "embedding_score", nullable = false)
    private BigDecimal embeddingScore;

    @Column(name = "final_score", nullable = false)
    private BigDecimal finalScore;

    @Column(name = "llm_justification", columnDefinition = "text")
    private String llmJustification;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public Integer getCandidateId() { return candidateId; }
    public void setCandidateId(Integer candidateId) { this.candidateId = candidateId; }
    public BigDecimal getTextualScore() { return textualScore; }
    public void setTextualScore(BigDecimal textualScore) { this.textualScore = textualScore; }
    public BigDecimal getLlmScore() { return llmScore; }
    public void setLlmScore(BigDecimal llmScore) { this.llmScore = llmScore; }
    public BigDecimal getEmbeddingScore() { return embeddingScore; }
    public void setEmbeddingScore(BigDecimal embeddingScore) { this.embeddingScore = embeddingScore; }
    public BigDecimal getFinalScore() { return finalScore; }
    public void setFinalScore(BigDecimal finalScore) { this.finalScore = finalScore; }
    public String getLlmJustification() { return llmJustification; }
    public void setLlmJustification(String llmJustification) { this.llmJustification = llmJustification; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
