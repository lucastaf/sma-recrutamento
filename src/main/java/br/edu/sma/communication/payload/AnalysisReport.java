package br.edu.sma.communication.payload;

public record AnalysisReport(long applicationId, Integer nota, String analisador, String erro) {
}
