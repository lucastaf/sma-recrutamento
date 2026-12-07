package br.edu.sma.analysis;

/** Os três scores da análise, cada um entre 0 e 100. */
public record Scores(double text, double llm, double embedding) {
    public Scores {
        requireRange("textual", text);
        requireRange("LLM", llm);
        requireRange("embeddings", embedding);
    }

    /** Score final: média aritmética dos três modelos. */
    public double average() {
        return (text + llm + embedding) / 3.0;
    }

    private static void requireRange(String name, double value) {
        if (Double.isNaN(value) || value < 0 || value > 100) {
            throw new IllegalArgumentException("Score " + name + " fora do intervalo 0–100: " + value);
        }
    }
}
