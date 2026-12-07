package br.edu.sma.service.analysis;

/** Score de 0 a 100 de um modelo, com justificativa opcional (usada pela LLM). */
public record ScoreResult(double score, String justification) {
    public ScoreResult(double score) {
        this(score, null);
    }
}
