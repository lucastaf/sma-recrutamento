package br.edu.sma.dto;

import java.math.BigDecimal;

public record AnalysisResponse(BigDecimal textualScore, BigDecimal llmScore, BigDecimal embeddingScore,
                               BigDecimal finalScore, String llmJustification) {
}
