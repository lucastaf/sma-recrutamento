package br.edu.sma.analysis;

/** Falha técnica em um dos modelos; a candidatura não é aprovada com scores inválidos. */
public class AnalysisException extends RuntimeException {
    public AnalysisException(String message) {
        super(message);
    }

    public AnalysisException(String message, Throwable cause) {
        super(message, cause);
    }
}
