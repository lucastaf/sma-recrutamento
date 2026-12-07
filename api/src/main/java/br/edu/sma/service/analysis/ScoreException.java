package br.edu.sma.service.analysis;

/** Um modelo de score falhou; a análise não deve ser aprovada com scores inválidos. */
public class ScoreException extends Exception {
    public ScoreException(String message) {
        super(message);
    }

    public ScoreException(String message, Throwable cause) {
        super(message, cause);
    }
}
