package br.edu.sma.service.analysis;

/** Resultado de uma análise mais a identificação de quem a produziu. */
public record AnalysisOutcome(ResumeAnalysisResult resultado, String analisador, String modelo) {
}
