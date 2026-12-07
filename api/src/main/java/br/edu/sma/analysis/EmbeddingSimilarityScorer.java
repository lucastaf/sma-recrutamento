package br.edu.sma.analysis;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.CosineSimilarity;
import org.springframework.stereotype.Component;

/** Similaridade de cosseno entre o currículo e a vaga (descrição + requisitos), levada de [-1,1] a [0,100]. */
@Component
public class EmbeddingSimilarityScorer {
    private final EmbeddingModel embeddingModel;

    public EmbeddingSimilarityScorer(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    public double score(String resumeText, String openingText) {
        Embedding resume = embeddingModel.embed(resumeText).content();
        Embedding opening = embeddingModel.embed(openingText).content();
        return normalize(CosineSimilarity.between(resume, opening));
    }

    /** ((c + 1) / 2) × 100, limitado a [0, 100] para absorver erros de arredondamento. */
    static double normalize(double cosine) {
        double score = (cosine + 1) / 2 * 100;
        return Math.max(0, Math.min(100, score));
    }
}
